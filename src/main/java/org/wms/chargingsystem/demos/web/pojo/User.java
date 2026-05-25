package org.wms.chargingsystem.demos.web.pojo;
import java.util.Date;

public class User {
    private Long id;
    private String username;
    private String phone;
    private Double balance; // 核心字段：钱包余额
    private Date createTime;

    // 0-普通车主，1-商家站长，2-总管理员
    private Integer role;
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // 👇 记得把你下面的 getter 和 setter 方法也同步改成 Long
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public User() {
    }

    public User(Long id, String username, String phone, Double balance, Date createTime, Integer role, String password) {
        this.id = id;
        this.username = username;
        this.phone = phone;
        this.balance = balance;
        this.createTime = createTime;
        this.role = role;
        this.password = password;
    }

    // 🌟 别忘了用快捷键 Alt + Insert 生成 Getter 和 Setter！
}
