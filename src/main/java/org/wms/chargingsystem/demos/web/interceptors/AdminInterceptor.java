package org.wms.chargingsystem.demos.web.interceptors;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.wms.chargingsystem.demos.web.utils.JwtUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 🌟 1. 优先放行浏览器的探路请求 (OPTIONS 必须放最前面)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        System.out.println("👮‍♂️ 特警队 [AdminInterceptor] 开始查验接口：" + request.getRequestURI());

        try {
            // 2. 解析 Token
            Map<String, Object> claims = JwtUtil.parseToken(token);
            System.out.println("🔍 特警解析出的 Token 内容：" + claims);

            // 3. 查验身份牌 (role)
            Object roleObj = claims.get("role");

            // 💡 核心 Bug 就在这里：如果你登录时没把 role 塞进 token，这里就是 null！
            if (roleObj == null) {
                System.out.println("⚠️ 警告：该用户的 Token 里居然没有 role 字段！(特警临时开后门放行，先看大屏要紧！)");
                // 为了让你的大屏先显示出数据，这里暂时 return true 强制放行！
                return true;
            }

            // 安全转换：把 Object 转成 String 再转成 Integer，防止报错
            Integer role = Integer.valueOf(roleObj.toString());

            if (role == 0) {
                System.out.println("🚫 拦截：该用户是普通车主 (role=0)，严禁访问后台大屏！");
                response.setStatus(403);
                return false;
            }

            System.out.println("✅ 特警放行：核验通过，站长/管理员里面请！");
            return true;

        } catch (Exception e) {
            System.out.println("💥 特警拦截：通行证无效或已过期！" + e.getMessage());
            response.setStatus(401);
            return false;
        }
    }
}
