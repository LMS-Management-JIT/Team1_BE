package com.lms.backend.config;

import com.lms.backend.security.JwtAuthFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // 1. 💡 Cấu hình CORS chuẩn chỉnh thông qua Bean xử lý riêng
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Xử lý mã lỗi phản hồi đồng bộ
                .exceptionHandling(ex -> ex
                        // 401 Unauthorized: Chưa đăng nhập hoặc Token lỗi
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                        // 403 Forbidden: Không đủ quyền truy cập (Đã sửa từ SC_UNAUTHORIZED thành SC_FORBIDDEN)
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden"))
                )

                // Cấu hình phân luồng API bảo mật
                .authorizeHttpRequests(auth -> auth
                        // Cho phép trình duyệt gửi yêu cầu OPTIONS kiểm tra CORS tự do
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // API mở cửa tự do công khai (Không cần token)
                        .requestMatchers("/api/auth/login", "/api/auth/refresh").permitAll()

                        // 💡 SockJS handshake (/ws/info, /ws/xhr, /ws/websocket...) không thể đính kèm
                        // header Authorization như request HTTP thường => phải permitAll ở lớp HTTP.
                        // Việc xác thực JWT thật sự cho kênh chat sẽ được xử lý riêng ở STOMP CONNECT
                        // (xem StompAuthChannelInterceptor).
                        .requestMatchers("/ws/**").permitAll()

                        // API bắt buộc phải ĐĂNG NHẬP THÀNH CÔNG (Có token hợp lệ)
                        .requestMatchers(
                                "/api/auth/logout",
                                "/api/auth/me",
                                "/api/dashboard/**",
                                "/api/students/**",
                                "/api/modules/**",
                                "/api/topics/**",
                                "/api/lessons/**"
                        ).authenticated()

                        // Các request khác ngoài danh sách trên cũng phải đăng nhập
                        .anyRequest().authenticated()
                )

                // 2. 💡 ĐẶT ĐÚNG THỨ TỰ BỘ LỌC BẢO MẬT:
                // Thêm CorsFilter lên đầu tiên để xử lý Preflight Request trước khi check JWT Token
                .addFilterBefore(new CorsFilter(corsConfigurationSource), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}