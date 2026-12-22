package com.vinhtho.drivingschool;

import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("local")
class ApiWorkflowTests {
    @LocalServerPort int port;
    @Autowired ObjectMapper mapper;
    @Autowired StringRedisTemplate redis;
    @Autowired JdbcTemplate db;
    @Autowired org.testcontainers.containers.GenericContainer<?> redisContainer;
    @Value("${ADMIN_PASSWORD}") String password;
    final HttpClient client=HttpClient.newHttpClient();

    HttpResponse<String> call(String method, String path, Object body, String token) throws Exception {
        var request=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path))
            .header("Content-Type","application/json")
            .header("X-Forwarded-For","198.51.100."+ThreadLocalRandom.current().nextInt(1,200));
        if (token!=null) request.header("Authorization","Bearer "+token);
        var payload=body==null ? HttpRequest.BodyPublishers.noBody() :
            HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));
        return client.send(request.method(method,payload).build(),HttpResponse.BodyHandlers.ofString());
    }

    JsonNode expect(int code,String method,String path,Object body,String token) throws Exception {
        var response=call(method,path,body,token);
        assertEquals(code,response.statusCode(),() -> method+" "+path);
        return response.body().isEmpty()? null : mapper.readTree(response.body());
    }
    @BeforeEach void resetLimits() {
        redis.delete(List.of("rate:login:127.0.0.1","rate:enroll:127.0.0.1"));
    }
    JsonNode login() throws Exception {
        return expect(200,"POST","/api/v1/auth/login",Map.of("email","admin@example.test","password",password),null);
    }

    @Test void healthSchemaAndCatalog() throws Exception {
        assertEquals("UP",expect(200,"GET","/actuator/health",null,null).get("status").asString());
        assertEquals(6,db.queryForObject("""
            select count(*) from pg_tables where schemaname='public' and rowsecurity
            """,Integer.class));
        assertEquals(0,db.queryForObject("select count(*) from pg_policies where schemaname='public'",Integer.class));
        assertTrue(expect(200,"GET","/api/v1/courses?size=2",null,null).get("totalElements").asInt()>=5);
        expect(400,"GET","/api/v1/courses?size=101",null,null);
        expect(200,"GET","/api/v1/posts/lich-tu-van",null,null);
        expect(401,"GET","/api/v1/admin/courses",null,null);
    }

    @Test void rotateAndRevokeRefreshTokens() throws Exception {
        var initial=login();
        var old=Map.of("refreshToken",initial.get("refreshToken").asString());
        var next=expect(200,"POST","/api/v1/auth/refresh",old,null);
        expect(401,"POST","/api/v1/auth/refresh",old,null);
        var rotated=Map.of("refreshToken",next.get("refreshToken").asString());
        assertNotEquals(old,rotated);
        expect(204,"POST","/api/v1/auth/logout",rotated,null);
        expect(401,"POST","/api/v1/auth/refresh",rotated,null);
    }

    @Test void serveCoursesDuringRedisOutage() throws Exception {
        redisContainer.execInContainer("redis-cli","CLIENT","PAUSE","6000","ALL");
        try {
            assertEquals("a1",expect(200,"GET","/api/v1/courses/a1",null,null).get("slug").asString());
        } finally {
            redisContainer.execInContainer("redis-cli","CLIENT","UNPAUSE");
        }
    }

    @Test void validateAndLimitRegistrationsByPeer() throws Exception {
        var error=expect(400,"POST","/api/v1/enrollments",Map.of(),null);
        assertTrue(error.get("errors").has("phone"));
        for (int i=1;i<5;i++) expect(400,"POST","/api/v1/enrollments",Map.of(),null);
        expect(429,"POST","/api/v1/enrollments",Map.of(),null);
        assertTrue(redis.getExpire("rate:enroll:127.0.0.1")>0);
    }

    @Test void limitLoginByPeer() throws Exception {
        for (int i=0;i<10;i++) expect(400,"POST","/api/v1/auth/login",Map.of(),null);
        expect(429,"POST","/api/v1/auth/login",Map.of(),null);
    }

    @Test void enrollWithoutClass() throws Exception {
        String course=expect(200,"GET","/api/v1/courses/a",null,null).get("id").asString();
        var input=Map.of("courseId",course,"fullName","Course Inquiry","phone","0901234567");
        assertTrue(expect(201,"POST","/api/v1/enrollments",input,null).has("id"));
        expect(409,"POST","/api/v1/enrollments",input,null);
    }

    @Test void mutationsInvalidatePublicData() throws Exception {
        String token=login().get("accessToken").asString();
        String path="/api/v1/admin/posts";
        var draft=new HashMap<String,Object>(Map.of("slug","test-post","title","First","summary","Summary","content","Text"));
        var id=expect(201,"POST",path,draft,token).get("id").asString();
        expect(404,"GET","/api/v1/posts/test-post",null,null);
        draft.put("publishedAt","2020-01-01T00:00:00Z");
        expect(200,"PUT",path+"/"+id,draft,token);
        assertEquals("First",expect(200,"GET","/api/v1/posts/test-post",null,null).get("title").asString());
        draft.put("title","Updated");
        expect(200,"PUT",path+"/"+id,draft,token);
        assertEquals("Updated",expect(200,"GET","/api/v1/posts/test-post",null,null).get("title").asString());
        expect(204,"DELETE",path+"/"+id,null,token);
        expect(404,"GET","/api/v1/posts/test-post",null,null);
    }

    @Test void competingConfirmationsAndCancellation() throws Exception {
        String token=login().get("accessToken").asString();
        String course=expect(200,"GET","/api/v1/courses/a1",null,null).get("id").asString();
        var session=expect(201,"POST","/api/v1/admin/class-sessions",Map.of("courseId",course,
            "startDate","2030-01-01","location","Test","capacity",1,"status","OPEN"),token).get("id").asString();
        String[] ids=new String[2];
        for (int i=0;i<2;i++) {
            var input=new HashMap<>(Map.of("courseId",course,"classSessionId",session,
                "fullName","Test Student","phone","090000000"+i));
            ids[i]=expect(201,"POST","/api/v1/enrollments",input,null).get("id").asString();
            input.put("phone","+8490000000"+i);
            expect(409,"POST","/api/v1/enrollments",input,null);
        }
        var pool=Executors.newFixedThreadPool(2);
        var gate=new CyclicBarrier(2);
        try {
            List<Future<Integer>> results=new ArrayList<>();
            for (String id:ids) results.add(pool.submit(() -> {
                gate.await(10,TimeUnit.SECONDS);
                return call("PATCH","/api/v1/admin/enrollments/"+id+"/status",Map.of("status","CONFIRMED"),token).statusCode();
            }));
            int first=results.get(0).get(15,TimeUnit.SECONDS);
            int second=results.get(1).get(15,TimeUnit.SECONDS);
            assertEquals(Set.of(200,409),Set.of(first,second));
            String winner=ids[first==200?0:1];
            String path="/api/v1/admin/enrollments/"+winner+"/status";
            expect(409,"PATCH",path,Map.of("status","CONFIRMED"),token);
            assertEquals(1,expect(200,"GET","/api/v1/admin/class-sessions/"+session,null,token).get("enrolledCount").asInt());
            expect(200,"PATCH",path,Map.of("status","CANCELLED"),token);
            assertEquals(0,expect(200,"GET","/api/v1/admin/class-sessions/"+session,null,token).get("enrolledCount").asInt());
        } finally { pool.shutdownNow(); }
    }
}
