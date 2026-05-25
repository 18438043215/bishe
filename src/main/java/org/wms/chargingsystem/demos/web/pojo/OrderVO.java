package org.wms.chargingsystem.demos.web.pojo;

import java.util.Date;

public class OrderVO {
    private String orderNo;       // 订单流水号
    private String stationName;   // 🌟 重点：站点名称（来自 t_station 表）
    private Integer pileId;       // 桩号
    private Date startTime;
    private Date endTime;
    private Double totalFee;
    private Integer status;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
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

    public OrderVO(String orderNo, String stationName, Integer pileId, Date startTime, Date endTime, Double totalFee, Integer status) {
        this.orderNo = orderNo;
        this.stationName = stationName;
        this.pileId = pileId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalFee = totalFee;
        this.status = status;
    }

    public OrderVO() {
    }
    // 🌟 请按下快捷键 Alt + Insert 生成 Getter 和 Setter ！
}
