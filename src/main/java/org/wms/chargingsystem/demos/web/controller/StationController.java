package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.wms.chargingsystem.demos.web.mapper.StationMapper;
import org.wms.chargingsystem.demos.web.pojo.Result;
import org.wms.chargingsystem.demos.web.pojo.Station;
import org.wms.chargingsystem.demos.web.service.StationService;
import java.util.List;

// 🌟 挂牌营业！
@RestController
public class StationController {

    // 把业务员叫过来接待
    @Autowired
    private StationService stationService;
    @Autowired
    private StationMapper stationMapper;

    // 当前端访问 /stations 时，执行这个查询操作
    @GetMapping("/stations")
    public Result<List<Station>> list() {
        // 1. 让业务员去查数据
        List<Station> stationList = stationService.selectAllStations();

        // 2. 把查到的数据装进咱们完美的“快递箱”里发给前端！
        return Result.success(stationList);
    }

    // 🌟 LBS 附近站点搜索接口
    // 前端（手机GPS）会把车主的当前经度 lng 和纬度 lat 传过来
    @GetMapping("/stations/nearby")
    public Result<List<org.wms.chargingsystem.demos.web.pojo.StationVO>> nearbyStations(Double lng, Double lat) {

        // 1. 如果前端没传坐标，咱们得防一手报错
        if (lng == null || lat == null) {
            return Result.error("无法获取您的当前位置！");
        }

        // 2. 让业务员去算距离、找站点
        List<org.wms.chargingsystem.demos.web.pojo.StationVO> nearbyList = stationService.getNearbyStations(lng, lat);

        // 3. 打包发给前端！
        return Result.success(nearbyList);
    }
    // 🌟 站长维护站点信息 (修改营业时间、设施)
    @PutMapping("/stations/update")
    public Result<String> updateStation(Integer stationId, String opentime, String facilities) {
        // 对应的 SQL: UPDATE t_station SET opentime=#{opentime}, facilities=#{facilities} WHERE id=#{stationId}
        stationMapper.updateInfo(stationId, opentime, facilities);
        return Result.success("站点信息维护成功！");
    }
}
