package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.wms.chargingsystem.demos.web.pojo.Station;
import java.util.List;

// @Mapper 注解告诉 Spring，这是一个 MyBatis 接口，它会自动去绑定刚才那张 XML 图纸
@Mapper
public interface StationMapper {
    // 这个方法名必须和 XML 里的 id="selectAllStations" 一模一样！
    List<Station> selectAllStations();

    // LBS 核心：传入车主的经度和纬度，查出附近的站点（返回升级版的 StationVO）
    List<org.wms.chargingsystem.demos.web.pojo.StationVO> selectNearbyStations(
            @org.apache.ibatis.annotations.Param("userLng") Double userLng,
            @org.apache.ibatis.annotations.Param("userLat") Double userLat);
    // 🌟 站长特权：动态更新站点的营业时间和配套设施
    @org.apache.ibatis.annotations.Update("UPDATE t_station SET opentime = #{opentime}, facilities = #{facilities} WHERE id = #{stationId}")
    void updateInfo(
            @org.apache.ibatis.annotations.Param("stationId") Integer stationId,
            @org.apache.ibatis.annotations.Param("opentime") String opentime,
            @org.apache.ibatis.annotations.Param("facilities") String facilities
    );
}
