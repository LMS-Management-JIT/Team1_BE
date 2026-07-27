package com.lms.backend.config;

import com.lms.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

/**
 * Xác thực JWT thật sự tại thời điểm STOMP CONNECT.
 * Vì handshake SockJS (/ws/info, /ws/xhr...) đã được permitAll ở SecurityConfig
 * (do trình duyệt không đính kèm header Authorization được cho các request đó),
 * nên việc kiểm tra token phải chuyển vào đây: đọc header "Authorization" mà
 * client STOMP gửi kèm trong connectHeaders khi publish frame CONNECT.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("STOMP CONNECT thiếu Authorization header hợp lệ");
                throw new org.springframework.messaging.MessagingException(
                        "Missing or invalid Authorization header for STOMP CONNECT");
            }

            try {
                String token = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (!jwtUtil.validateToken(token, userDetails)) {
                    throw new org.springframework.messaging.MessagingException("Invalid or expired token");
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                // Gắn Principal vào session STOMP để các @MessageMapping sau này
                // có thể lấy được người dùng hiện tại nếu cần.
                accessor.setUser(authToken);
            } catch (org.springframework.messaging.MessagingException e) {
                throw e;
            } catch (Exception e) {
                log.warn("STOMP CONNECT JWT không hợp lệ: {}", e.getMessage());
                throw new org.springframework.messaging.MessagingException("Invalid or expired token", e);
            }
        }

        return message;
    }
}