package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.*;
import org.wms.chargingsystem.demos.web.pojo.Pile;
import java.util.List;
import java.util.Map;

@Mapper
public interface PileMapper {

    // ==========================================
    // 🔍 基础查询雷达区
    // ==========================================

    // 查找充电桩 (依靠 XML 图纸)
    List<Pile> selectPilesByStationId(Integer stationId);

    // 查询充电桩 (依靠 XML 图纸)
    Pile selectById(Integer id);

    @Select("SELECT * FROM t_pile")
    List<Pile> selectAll();

    // 根据二维码里的编号找电桩
    @Select("SELECT * FROM t_pile WHERE pile_code = #{pileCode}")
    Pile selectByPileCode(String pileCode);

    // 统计全网一共有多少根充电桩
    @Select("SELECT COUNT(*) FROM t_pile")
    Integer countAllPiles();

    // 按状态统计数量 (依靠 XML 图纸)
    Integer countByStatus(Integer status);

    // 获取全域电桩实时台账 (按时间倒序)
    @Select("SELECT * FROM t_pile ORDER BY id DESC")
    List<Map<String, Object>> getAllPiles();


    // ==========================================
    // ⚙️ 核心状态调度区 (彻底解决撞车问题)
    // ==========================================

    // 1. 给以前老业务用的状态修改 (依靠 XML 图纸)
    void updatePileStatus(@Param("pileId") Integer pileId, @Param("status") Integer status);

    // 2. 供 AdminPileController 使用的：按 物理编号 修改状态
    @Update("UPDATE t_pile SET status = #{status} WHERE pile_code = #{pileCode}")
    void updateStatus(@Param("pileCode") String pileCode, @Param("status") int status);

    // 3. 供 刚才写的 TPM 管理大屏使用的：按 ID 强制修改状态
    @Update("UPDATE t_pile SET status = #{status} WHERE id = #{id}")
    void updateStatusById(@Param("id") Long id, @Param("status") Integer status);


    // ==========================================
    // 🛠️ 增删改基地
    // ==========================================

    // 部署新充电桩
    @Insert("INSERT INTO t_pile (pile_code, station_id, current_price, status) VALUES (#{pileCode}, #{stationId}, #{basePrice}, 0)")
    void insertPile(@Param("pileCode") String pileCode, @Param("stationId") Integer stationId, @Param("basePrice") Double basePrice);

    // 站长特权：修改电价 (依靠 XML 图纸)
    void updatePrice(@Param("id") Integer id, @Param("price") Double price);

    // 站长特权：物理抹除一根废弃的充电桩
    @Delete("DELETE FROM t_pile WHERE id = #{id}")
    void deleteById(Integer id);
}
