package org.wms.chargingsystem.demos.web.pojo;

import java.util.Date;

// 映射数据库 t_pile 表的实体类
public class Pile {
    private Integer id;
    private String pileCode;     // 物理编号
    private Integer stationId;   // 归属站点ID (连接 t_station 的桥梁)
    private Integer status;      // 状态：0-空闲, 1-充电中...
    private Double currentPrice; // 当前计费单价
    private Date createTime;
    private Date updateTime;

    public Pile() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPileCode() {
        return pileCode;
    }

    public void setPileCode(String pileCode) {
        this.pileCode = pileCode;
    }

    public Integer getStationId() {
        return stationId;
    }

    public void setStationId(Integer stationId) {
        this.stationId = stationId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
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

    public Pile(Integer id, String pileCode, Integer stationId, Integer status, Double currentPrice, Date createTime, Date updateTime) {
        this.id = id;
        this.pileCode = pileCode;
        this.stationId = stationId;
        this.status = status;
        this.currentPrice = currentPrice;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }
}
