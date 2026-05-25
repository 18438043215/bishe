package org.wms.chargingsystem.demos.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.wms.chargingsystem.demos.web.interceptors.AdminInterceptor;
import org.wms.chargingsystem.demos.web.interceptors.LoginInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;
    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 让大队长上岗！
        registry.addInterceptor(loginInterceptor)
                // 排除登录接口（让所有人都能进来买票）
                // 把原来的排除那行改成这样
                .excludePathPatterns("/user/login", "/user/register", "/doc.html", "/webjars/**", "/error")
                // 拦截其他所有接口！（开始充电、结束充电、搜附近等，统统要查手环）
                .addPathPatterns("/**");
        // 2. 🌟 派特警死守高危接口！（注意顺序，特警排在大队长后面）
        registry.addInterceptor(adminInterceptor)
                // 专门拦截 /piles 开头的所有修改接口（比如昨天写的改价接口 /piles/{id}/price）
                .addPathPatterns("/piles/**")
                // 未来还可以加上 /admin/** 等等
                .addPathPatterns("/admin/**");
    }


}
