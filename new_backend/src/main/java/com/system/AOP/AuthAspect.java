package com.system.AOP;

import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
public class AuthAspect {

    @Autowired
    private JwtUtil jwtUtil;

    @Around("@annotation(com.system.annotation.RequireAuth)")
    public Object checkAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            // 获取当前请求
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "请求上下文为空");
            }

            HttpServletRequest request = attributes.getRequest();

            // 从请求头获取token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "未提供有效的认证令牌");
            }

            String token = authHeader.replace("Bearer ", "");

            // 解析和验证token - 使用注入的jwtUtil实例方法
            if (!jwtUtil.validateToken(token)) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无效或过期的认证令牌");
            }

            // 获取用户ID - 使用注入的jwtUtil实例方法
            String userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无法解析用户信息");
            }

            // 可以在这里添加权限检查逻辑
            // 例如获取角色，检查权限等
            String userRole = jwtUtil.getRoleFromToken(token);
            log.info("用户认证通过: userId={}, role={}", userId, userRole);

            // 将用户信息存储到请求属性中，方便后续使用
            request.setAttribute("userId", userId);
            request.setAttribute("userRole", userRole);

            // 继续执行原方法
            return joinPoint.proceed();

        } catch (Exception e) {
            log.error("权限校验失败", e);
            return ResponseResult.errorResult(
                    AppHttpCodeEnum.NO_OPERATOR_AUTH, "权限校验失败");
        }
    }
}