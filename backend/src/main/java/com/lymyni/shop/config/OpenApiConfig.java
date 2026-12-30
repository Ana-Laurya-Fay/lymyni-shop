package com.lymyni.shop.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Swagger (spec §19): title, description, and an "Authorize" button for logging in with HTTP Basic
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Lymyni's Online Shop API",
                version = "1.0",
                description = "Stencils and face/body-painting classes. "
                        + "Test accounts: admin, lymyni (vendor), emma (customer). Password: Test1234!"),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {
}
