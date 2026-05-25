package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.*;
import org.wms.chargingsystem.demos.web.pojo.User;

import java.math.BigDecimal;

@Mapper
public interface UserMapper {
    // 🌟 统计全网一共有多少个注册用户
    @org.apache.ibatis.annotations.Select("SELECT COUNT(*) FROM t_user")
    Integer countAllUsers();
    // 查余额：根据ID查车主
    // 扣钱：更新车主余额
    void updateBalance(@org.apache.ibatis.annotations.Param("id") Integer id,
                       @org.apache.ibatis.annotations.Param("balance") Double balance);
    // 🌟 核心修改：使用 OR 逻辑，同时匹配 id 和 username
    @Select("select * from t_user where (id = #{loginKey} or username = #{loginKey}) " +
            "and password = #{password} limit 1")
    User login(@Param("loginKey") String loginKey, @Param("password") String password);

    // 1. 登录用的 SQL (之前写好的)

    // 2. 注册用的 SQL 🌟
    // 这里的参数名 #{username} 等必须和 User 实体类里的属性名一模一样
    // 🌟 注册 SQL 改为不包含 id
    @Insert("insert into t_user(username, password, role) " +
            "values(#{username}, #{password}, #{role})")
// 如果你想在执行完 insert 后获取到那个自动生成的 ID，可以加下面这个注解：
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(User user);

    User selectById(Integer id);

    @Update("UPDATE t_user SET balance = balance + #{amount} WHERE id = #{userId}")
    void addBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Select("SELECT balance FROM t_user WHERE id = #{userId}")
    BigDecimal getBalance(@Param("userId") Long userId);
}
