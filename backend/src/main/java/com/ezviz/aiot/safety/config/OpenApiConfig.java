package com.ezviz.aiot.safety.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info().title("EZVIZ AIoT Safety API").version("v0.2").description("Smart construction site safety management APIs."))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }

    @Bean
    GroupedOpenApi authApi() { return GroupedOpenApi.builder().group("auth").pathsToMatch("/api/auth/**").build(); }
    @Bean
    GroupedOpenApi deviceVideoApi() { return GroupedOpenApi.builder().group("device-video").pathsToMatch("/api/devices/**", "/api/video/**").build(); }
    @Bean
    GroupedOpenApi alarmWorkflowApi() { return GroupedOpenApi.builder().group("alarm-workflow").pathsToMatch("/api/alarms/**").build(); }
    @Bean
    GroupedOpenApi aiRuleApi() { return GroupedOpenApi.builder().group("ai-rule").pathsToMatch("/api/ai-rules/**", "/api/ai-events/**").build(); }
    @Bean
    GroupedOpenApi organizationApi() { return GroupedOpenApi.builder().group("organization").pathsToMatch("/api/personnel/**", "/api/teams/**", "/api/areas/**", "/api/electronic-fences/**").build(); }
    @Bean
    GroupedOpenApi systemApi() { return GroupedOpenApi.builder().group("system").pathsToMatch("/api/system/**", "/api/audit-logs/**").build(); }
    @Bean
    GroupedOpenApi notificationApi() { return GroupedOpenApi.builder().group("notification").pathsToMatch("/api/notifications/**", "/api/message-templates/**").build(); }
    @Bean
    GroupedOpenApi ezvizApi() { return GroupedOpenApi.builder().group("ezviz-integration").pathsToMatch("/api/ezviz/**").build(); }
    @Bean
    GroupedOpenApi dashboardApi() { return GroupedOpenApi.builder().group("dashboard").pathsToMatch("/api/dashboard/**").build(); }
    @Bean
    GroupedOpenApi liveApi() { return GroupedOpenApi.builder().group("live").pathsToMatch("/api/live/**").build(); }
    @Bean
    GroupedOpenApi faceApi() { return GroupedOpenApi.builder().group("face").pathsToMatch("/api/face/**").build(); }
    @Bean
    GroupedOpenApi fireDetectionApi() { return GroupedOpenApi.builder().group("fire-detection").pathsToMatch("/api/detect/fire/**").build(); }
    @Bean
    GroupedOpenApi helmetDetectionApi() { return GroupedOpenApi.builder().group("helmet-detection").pathsToMatch("/api/detect/helmet/**").build(); }
    @Bean
    GroupedOpenApi vestDetectionApi() { return GroupedOpenApi.builder().group("vest-detection").pathsToMatch("/api/detect/vest/**").build(); }
    @Bean
    GroupedOpenApi detectionRecordApi() { return GroupedOpenApi.builder().group("detection-records").pathsToMatch("/api/detect/records/**").build(); }
}
