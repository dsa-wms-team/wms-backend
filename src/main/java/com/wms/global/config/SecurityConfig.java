package com.wms.global.config;

import com.wms.global.error.ErrorCode;
import com.wms.global.response.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

/**
 * 임시 보안 설정. 로그인(F-01)을 만들 때 JWT 쿠키 인증을 여기에 붙인다.
 * 지금은 로그인 수단이 없어서, permitAll에 없는 주소는 모두 401이다.
 * 새 API를 로그인 없이 시험해 보려고 permitAll에 추가했다면 커밋 전에 되돌린다.
 *
 * <p>CORS 설정은 아직 없다. 프론트를 다른 주소에 배포하면 SameSite=Strict 쿠키가 전달되지 않을 수 있어서,
 * 로그인을 만들기 전에 배포 주소 구성을 먼저 정한다.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 컨트롤러·서비스에서 @PreAuthorize("hasRole('ADMIN')")를 쓸 수 있다
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        return http
                // 토큰 쿠키를 SameSite=Strict로 주기로 해서 CSRF 토큰은 쓰지 않는다 (F-01)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/examples/**").permitAll() // [운영 전 삭제] 예시 API를 열어 둔 줄
                        .anyRequest().authenticated())
                // 필터에서 거부되면 GlobalExceptionHandler를 거치지 않으므로 여기서 직접 응답을 쓴다
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> write(res, jsonMapper, ErrorCode.UNAUTHORIZED))
                        .accessDeniedHandler((req, res, ex) -> write(res, jsonMapper, ErrorCode.FORBIDDEN)))
                .build();
    }

    private void write(HttpServletResponse response, JsonMapper jsonMapper, ErrorCode code) throws IOException {
        response.setStatus(code.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8"); // 없으면 한글이 깨진다
        response.getWriter().write(jsonMapper.writeValueAsString(ApiResponse.fail(code, code.getMessage(), null)));
    }
}
