package org.wms.chargingsystem.demos.web.pojo;

import java.time.LocalTime;

public class PriceRule {
    private Integer id;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer periodType;
    private Double elecPrice;
    private Double servicePrice;

    public PriceRule() {
    }

    public PriceRule(Integer id, LocalTime startTime, LocalTime endTime, Integer periodType, Double elecPrice, Double servicePrice) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.periodType = periodType;
        this.elecPrice = elecPrice;
        this.servicePrice = servicePrice;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Integer getPeriodType() {
        return periodType;
    }

    public void setPeriodType(Integer periodType) {
        this.periodType = periodType;
    }

    public Double getElecPrice() {
        return elecPrice;
    }

    public void setElecPrice(Double elecPrice) {
        this.elecPrice = elecPrice;
    }

    public Double getServicePrice() {
        return servicePrice;
    }

    public void setServicePrice(Double servicePrice) {
        this.servicePrice = servicePrice;
    }
    // 🚀 请用 IDEA 快捷键 (Alt+Insert) 生成所有 Getter 和 Setter
}
