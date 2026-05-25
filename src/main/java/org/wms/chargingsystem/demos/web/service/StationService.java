package org.wms.chargingsystem.demos.web.service;

import org.wms.chargingsystem.demos.web.pojo.Station;
import java.util.List;

public interface StationService {
    // 业务：查询所有的充电站点
    List<Station> selectAllStations();

    // LBS 核心：查询附近的充电站（注意返回值变成了我们升级版的 StationVO！）
    List<org.wms.chargingsystem.demos.web.pojo.StationVO> getNearbyStations(Double userLng, Double userLat);
}
