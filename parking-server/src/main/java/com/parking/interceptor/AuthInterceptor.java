package com.parking.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.config.SecurityProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final SecurityProperties securityProperties;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String method = request.getMethod();

        log.debug("请求拦截 - Method: {}, URI: {}", method, uri);

        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        if (uri.contains("/api/gate/verify") || uri.contains("/api/gate/health")) {
            return verifyHardwareRequest(request, response);
        }

        if (uri.contains("/api/users/login")) {
            return true;
        }

        return verifyUserToken(request, response);
    }

    private boolean verifyHardwareRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String apiKey = request.getHeader(securityProperties.getHardwareHeader());

        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("硬件请求缺少 API Key - URI: {}", request.getRequestURI());
            sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "缺少硬件 API Key");
            return false;
        }

        if (!securityProperties.getHardwareApiKey().equals(apiKey)) {
            log.warn("硬件请求 API Key 无效 - URI: {}, Key: {}", request.getRequestURI(), apiKey);
            sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "无效的硬件 API Key");
            return false;
        }

        log.debug("硬件请求验证通过 - URI: {}", request.getRequestURI());
        return true;
    }

    private boolean verifyUserToken(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String userToken = request.getHeader(securityProperties.getUserTokenHeader());

        if (userToken == null || userToken.isEmpty()) {
            log.warn("用户请求缺少 Token - URI: {}", request.getRequestURI());
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            return false;
        }

        log.debug("用户 Token 验证通过 - URI: {}", request.getRequestURI());
        return true;
    }

    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws Exception {
        response.setStatus(statusCode);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", message);
        errorResponse.put("code", statusCode);

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
