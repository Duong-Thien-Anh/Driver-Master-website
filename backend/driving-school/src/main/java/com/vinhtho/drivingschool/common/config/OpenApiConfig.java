package com.vinhtho.drivingschool.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean OpenAPI drivingSchoolApi() {
        return new OpenAPI().info(new Info().title("Driving School API").version("v1"))
            .components(new Components().addSecuritySchemes("adminJwt",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }

    @Bean OpenApiCustomizer adminAuthorization() {
        return api -> api.getPaths().forEach((path, item) -> {
            if (path.startsWith("/api/v1/admin/"))
                item.readOperations().forEach(op -> op.addSecurityItem(new SecurityRequirement().addList("adminJwt")));
        });
    }
}
