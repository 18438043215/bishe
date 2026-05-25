package org.wms.chargingsystem.demos.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.pojo.Pile;
import java.util.List;

@Service
public class PileServiceImpl implements PileService {

    @Autowired
    private PileMapper pileMapper;

    @Override
    public List<Pile> selectPilesByStationId(Integer stationId) {
        // 呼叫仓管员干活
        return pileMapper.selectPilesByStationId(stationId);
    }

    // ... 保持原有的 getPilesByStationId 不动，在下面新增：

    @Override
    public void updatePilePrice(Integer pileId, Double newPrice) {
        // 🌟 防御性编程：价格绝不能小于 0！
        if (newPrice == null || newPrice < 0) {
            throw new RuntimeException("修改失败：电价输入不合法，绝不能为负数！");
        }

        // 校验通过，呼叫仓管员改价
        pileMapper.updatePrice(pileId, newPrice);
    }
}
