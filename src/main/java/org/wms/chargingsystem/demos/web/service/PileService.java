package org.wms.chargingsystem.demos.web.service;

import org.wms.chargingsystem.demos.web.pojo.Pile;
import java.util.List;

public interface PileService {
    // 业务：根据站点ID查充电桩
    List<Pile> selectPilesByStationId(Integer stationId);
    // 业务：修改充电桩价格
    void updatePilePrice(Integer pileId, Double newPrice);
}
