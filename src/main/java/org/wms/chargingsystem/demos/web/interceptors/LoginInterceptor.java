package org.wms.chargingsystem.demos.web.interceptors;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.wms.chargingsystem.demos.web.utils.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

// @Component 让 Spring 把这个安保大队长招进公司
@Component
public class LoginInterceptor implements HandlerInterceptor {

    // 🌟 核心魔法：在请求到达 Controller 之前，先过我这一关！
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 1. 从 HTTP 请求的头部 (Header) 里找一个叫 Authorization 的通行证
        String token = request.getHeader("Authorization");
        // 🌟 加上这句打印，看看后端到底收到了啥
        System.out.println("🚨 拦截器收到的 Token: " + token);
        // 2. 尝试验明正身
        try {
            // 🌟 加上这句打印，看看后端到底收到了啥
            System.out.println("🚨 拦截器收到的 Token: " + token);
            // 如果解析成功，说明手环是真的，放行！
            Map<String, Object> claims = JwtUtil.parseToken(token);
            return true;
        } catch (Exception e) {

            // 如果解析失败（没带手环、手环过期、或者造假），直接拦截！
            response.setStatus(401); // 401 代表 Unauthorized (未授权)
            return false; // 严禁通行！
        }
    }
}
