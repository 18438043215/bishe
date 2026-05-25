package org.wms.chargingsystem.demos.web.pojo;

// 企业级统一接口返回包装类
public class Result<T> {
    private Integer code; // 状态码：200代表成功，500代表失败
    private String msg;   // 提示信息
    private T data;       // 实际的数据

    // 成功（没有数据返回，例如删除、修改成功）
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.code = 200;
        result.msg = "操作成功";
        return result;
    }

    // 成功（有数据返回，例如查询）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.msg = "操作成功";
        result.data = data;
        return result;
    }

    // 失败（系统报错时用）
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.code = 500;
        result.msg = msg;
        return result;
    }

    // Getter 和 Setter
    public Integer getCode() { return code; }
    public void setCode(Integer code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
