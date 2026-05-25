package org.wms.chargingsystem.demos.web.pojo;

import java.util.Date;

// 映射 t_order 订单表的实体类
public class Order {
    private Integer id;
    private String orderNo;     // 流水号
    private Integer userId;     // 车主ID
    private Integer pileId;     // 充电桩ID
    private Date startTime;
    private Date endTime;
    private Double totalFee;
    private Integer status;     // 订单状态：0-充电中, 1-已结束待支付, 2-已完成
    private Date createTime;
    private Date updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getPileId() {
        return pileId;
    }

    public void setPileId(Integer pileId) {
        this.pileId = pileId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(Double totalFee) {
        this.totalFee = totalFee;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Order() {
    }

    public Order(Integer id, String orderNo, Integer userId, Integer pileId, Date startTime, Date endTime, Double totalFee, Integer status, Date createTime, Date updateTime) {
        this.id = id;
        this.orderNo = orderNo;
        this.userId = userId;
        this.pileId = pileId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalFee = totalFee;
        this.status = status;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }
// 🌟 请在这里按下快捷键 Alt + Insert 生成 Getter 和 Setter ！
}
