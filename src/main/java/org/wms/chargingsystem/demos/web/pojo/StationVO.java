package org.wms.chargingsystem.demos.web.pojo;

// 继承原来的 Station，这样它就拥有了站点的所有属性
public class StationVO extends Station {

    // 🌟 新增一个专属字段：距离（单位：公里）
    private Double distance;

    // 生成 Getter 和 Setter
    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

}
