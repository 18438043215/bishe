package org.wms.chargingsystem.demos.web.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    // 🌟 这是门卫大爷的“绝对机密印章”！一旦泄露，别人就能伪造通行证。
    // 在真实企业里，这串字符会极其复杂且经常更换。
    private static final String KEY = "wms-charging-system-super-secret-key";

    // 1. 颁发手环 (生成 JWT 令牌)
    public static String genToken(Map<String, Object> claims) {
        return JWT.create()
                .withClaim("claims", claims) // 把车主的信息（比如ID和名字）写进手环里
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 12)) // 设置手环 12 小时后自动失效
                .sign(Algorithm.HMAC256(KEY)); // 盖上机密印章！
    }

    // 2. 验明正身 (解析 JWT 令牌)
    public static Map<String, Object> parseToken(String token) {
        // 如果手环过期了，或者印章不对（被篡改过），这里会直接抛出异常，当场拦下！
        return JWT.require(Algorithm.HMAC256(KEY))
                .build()
                .verify(token)
                .getClaim("claims")
                .asMap();
    }
}
