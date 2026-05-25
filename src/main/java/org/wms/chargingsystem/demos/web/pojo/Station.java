package org.wms.chargingsystem.demos.web.pojo;

import java.util.Date;

// 映射数据库 t_station 表的实体类
public class Station {
    private Integer id;
    private String stationName; // 对应 station_name
    private String address;
    private Double longitude;   // 经度
    private Double latitude;    // 纬度
    private String openTime;    // 对应 open_time
    private String facilities;
    private Integer operatorId; // 对应 operator_id
    private Integer status;
    private Date createTime;    // 对应 create_time
    private Date updateTime;    // 对应 update_time

    // Getter 和 Setter 自动生成完毕
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }
    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }
    public Integer getOperatorId() { return operatorId; }
    public void setOperatorId(Integer operatorId) { this.operatorId = operatorId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public Station() {
    }

    public Station(Integer id, String stationName, String address, Double longitude, Double latitude, String openTime, String facilities, Integer operatorId, Integer status, Date createTime, Date updateTime) {
        this.id = id;
        this.stationName = stationName;
        this.address = address;
        this.longitude = longitude;
        this.latitude = latitude;
        this.openTime = openTime;
        this.facilities = facilities;
        this.operatorId = operatorId;
        this.status = status;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }
}
