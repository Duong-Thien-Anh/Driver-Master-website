package com.vinhtho.drivingschool;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {
    @Bean
    org.springframework.test.context.DynamicPropertyRegistrar testSecrets() {
        String password = java.util.UUID.randomUUID().toString();
        String secret = java.util.UUID.randomUUID().toString();
        return registry -> {
            registry.add("ADMIN_EMAIL", () -> "admin@example.test");
            registry.add("ADMIN_PASSWORD", () -> password);
            registry.add("JWT_SECRET", () -> secret);
        };
    }

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(DockerImageName.parse("postgres:17"));
	}

	@Bean
	@ServiceConnection(name = "redis")
	GenericContainer<?> redisContainer() {
		return new GenericContainer<>(DockerImageName.parse("redis:7-alpine")).withExposedPorts(6379);
	}

}


