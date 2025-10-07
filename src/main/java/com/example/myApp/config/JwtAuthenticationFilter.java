package com.example.myApp.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.myApp.service.UserService;
import com.example.myApp.util.JwtUtil;

import io.jsonwebtoken.Claims; // Claims 임포트 추가
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtUtil jwtUtil;
    private final UserService userService;

    // 💡 임시 비밀번호 사용자가 접근할 수 있는 유일한 경로
    private static final String ALLOWED_PATH_FOR_TEMP_USER = "/bibleApi/auth/update/password"; 
                                                              // 실제 비밀번호 변경 API 경로로 수정하세요.

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        log.info("JwtAuthenticationFilter 실행: URI = {}", request.getRequestURI());

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Authorization 헤더가 없거나 Bearer 타입이 아님");
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);

        // --- 수정된 부분 ---

        // JwtUtil의 validateToken 대신, getClaims를 호출하여 한 번에 처리합니다.
        // getClaims 내부에서 유효성 검증 예외 처리가 되어있어야 합니다. (이전 답변 참고)
        Claims claims = null;
        try {
            claims = jwtUtil.getClaims(token);
        } catch (Exception e) {
            log.warn("유효하지 않은 JWT 토큰: {}", e.getMessage());
        }

        if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            String userId = claims.getSubject();
            String status = claims.get("status", String.class); // "status" 클레임 추출
            log.info("토큰 유효, userId: {}, status: {}", userId, status);

            // 2. 'status' 클레임을 확인하여 임시 비밀번호 사용자인지 체크
            if ("TEMPORARY".equals(status)) {
                String requestURI = request.getRequestURI();
                log.info("임시 비밀번호 사용자 접근. 요청 URI: {}", requestURI);

                // 3. 허용된 URL이 아닌 경우 접근을 차단 (403 Forbidden)
                if (!ALLOWED_PATH_FOR_TEMP_USER.equals(requestURI)) {
                    log.warn("임시 비밀번호 사용자가 허용되지 않은 API에 접근 시도: {}", requestURI);
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "비밀번호를 변경해야 합니다.");
                    return; // 필터 체인 중단
                }
            }
            
            // 4. 임시 사용자가 허용된 URL에 접근하거나, 일반 사용자인 경우 정상적으로 인증 처리
            UserDetails userDetails = userService.loadUserByUsername(userId);
            
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            log.info("SecurityContext에 인증 정보 저장 완료");
        }
        
        // --- 수정된 부분 끝 ---

        filterChain.doFilter(request, response);
    }
}