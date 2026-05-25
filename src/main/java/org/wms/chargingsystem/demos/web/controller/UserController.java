package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wms.chargingsystem.demos.web.mapper.UserMapper;
import org.wms.chargingsystem.demos.web.pojo.Result;
import org.wms.chargingsystem.demos.web.pojo.User;
import org.wms.chargingsystem.demos.web.utils.JwtUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /**
     * 🔐 终极版登录：支持 JSON 体传参，兼容 id 或 username 登录
     */
    @PostMapping("/user/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        // 🚀 兼容性处理：优先取 id，取不到再取 username
        String account = params.get("id");
        if (account == null || account.isEmpty()) {
            account = params.get("username");
        }

        String password = params.get("password");

        // 🛡️ 防空校验
        if (account == null || password == null) {
            return Result.error("账号和密码不能为空");
        }

        // 调用 Mapper 进行数据库比对
        User user = userMapper.login(account, password);

        if (user != null) {
            // 1. 组装 JWT 载荷 (Payload)
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("role", user.getRole());

            // 2. 生成令牌
            String token = JwtUtil.genToken(claims);

            // 3. 返回给前端所需的所有核心凭证
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("role", user.getRole()); // 0:车主, 1:商家, 2:总管
            result.put("id", user.getId());
            result.put("username", user.getUsername());

            System.out.println("✅ 用户 [" + account + "] 登录成功，角色为: " + user.getRole());
            return Result.success(result);
        }

        return Result.error("账号或密码错误");
    }

    /**
     * 📝 注册接口：增加安全拦截与前后台参数容错
     */
    @PostMapping("/user/register")
    public Result<String> register(@RequestBody User user) {

        // 🚀 终极容错：如果前端把手机号装在 id 里传过来了，而 username 是空的
        // 我们直接“移花接木”，把 id 的值复制给 username！
        if (user.getUsername() == null && user.getId() != null) {
            user.setUsername(String.valueOf(user.getId()));
        }

        // 🛡️ 安全防线：如果前端恶意传 role=2 (管理员)，直接打回
        if (user.getRole() != null && user.getRole() == 2) {
            return Result.error("权限不足：系统管理员账号需由内部分配！");
        }

        // 再次校验核心字段是否齐全
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("注册信息不完整，请检查输入的账号或密码");
        }

        // 执行注册
        try {
            userMapper.register(user);
            return Result.success("注册成功！");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("注册失败：该账号已被占用或数据库异常");
        }
    }

    /**
     * 💰 个人金库充值接口：拦截 Token 并执行数据库加款
     */
    @PostMapping("/user/recharge")
    public Result<String> recharge(@RequestHeader("Authorization") String token,
                                   @RequestBody Map<String, Object> params) {
        try {
            // 1. 获取前端传来的充值金额 (使用 BigDecimal 保证财务精度)
            String amountStr = params.get("amount").toString();
            BigDecimal amount = new BigDecimal(amountStr);

            // 2. 身份破译：从 Token 中动态解析出当前车主的 userId
            Map<String, Object> claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("id").toString());

            // 3. 呼叫底层数据库火力支援，执行加钱操作
            userMapper.addBalance(userId, amount);

            System.out.println("💰 充值成功：用户ID [" + userId + "] 充值了 " + amount + " 元");
            return Result.success("充值成功！");

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("充值失败，请检查身份凭证或金额格式");
        }
    }

    /**
     * 🏦 获取当前用户的真实金库余额
     */
    @GetMapping("/user/balance")
    public Result<BigDecimal> getBalance(@RequestHeader("Authorization") String token) {
        try {
            // 1. 从 Token 中解析出当前车主的 userId
            Map<String, Object> claims = JwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.get("id").toString());

            // 2. 去数据库查真实余额
            BigDecimal balance = userMapper.getBalance(userId);

            return Result.success(balance);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取余额失败");
        }
    }
}
