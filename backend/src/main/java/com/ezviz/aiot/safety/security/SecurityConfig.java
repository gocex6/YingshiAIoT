package com.ezviz.aiot.safety.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/ezviz/webhook/alarm").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/video/stream/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/ezviz/token/refresh").hasAuthority("ezviz:token:refresh")
                        .requestMatchers(HttpMethod.PUT, "/api/ezviz/alarm-type-mappings/**").hasAuthority("ezviz:alarm_mapping:manage")
                        .requestMatchers(HttpMethod.POST, "/api/devices/sync").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.POST, "/api/devices/onboard").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.PUT, "/api/devices/**").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.DELETE, "/api/devices/**").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.POST, "/api/ai-rules/**").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.PUT, "/api/ai-rules/**").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.PATCH, "/api/ai-rules/**").hasAuthority("device:manage")
                        .requestMatchers(HttpMethod.POST, "/api/alarms/*/confirm", "/api/alarms/*/dispatch", "/api/alarms/*/rectify", "/api/alarms/*/close").hasAuthority("workflow:manage")
                        .requestMatchers("/api/personnel/**", "/api/teams/**", "/api/areas/**", "/api/electronic-fences/**").hasAuthority("people:manage")
                        .requestMatchers("/api/system/**", "/api/message-templates/**").hasAuthority("system:manage")
                        .requestMatchers("/api/live/**").hasAuthority("device:manage")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.getWriter().write("{\"code\":\"UNAUTHORIZED\",\"message\":\"未登录或登录已失效\"}");
                        })
                )
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
