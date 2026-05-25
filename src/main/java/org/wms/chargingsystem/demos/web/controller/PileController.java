package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.pojo.Result;
import org.wms.chargingsystem.demos.web.pojo.Pile;
import org.wms.chargingsystem.demos.web.service.PileService;

import java.util.List;

@RestController
public class PileController {

    @Autowired
    private PileService pileService;
    @Autowired
    private PileMapper pileMapper;

    // ==========================================
    // 🔍 查询雷达区
    // ==========================================

    // 🌟 查充电桩，按站点查
    @GetMapping("/piles/station/{stationId}")
    public Result<List<Pile>> getPilesByStation(@PathVariable Integer stationId) {
        List<Pile> pileList = pileService.selectPilesByStationId(stationId);
        return Result.success(pileList);
    }

    // 🌟 管理员专属：获取全域充电桩列表
    @GetMapping("/piles/list")
    public Result<List<Pile>> getAllPiles() {
        System.out.println("👉 1. 成功进入 Controller，准备查数据库...");
        List<Pile> pileList = pileMapper.selectAll();
        System.out.println("✅ 2. 数据库查完了！准备发给前端...");
        return Result.success(pileList);
    }

    // ==========================================
    // ⚙️ TPM 综合调度指令区
    // ==========================================

    // 🌟 站长专属：修改充电桩电价
    @PutMapping("/piles/{id}/price")
    public Result<String> updatePrice(@PathVariable Integer id, Double newPrice) {
        pileService.updatePilePrice(id, newPrice);
        return Result.success("价格修改成功！当前新价格为：" + newPrice + "元/度");
    }

    // 🔧 TPM强制调度：一键停机维保 / 恢复通电
    @PutMapping("/piles/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        pileMapper.updateStatusById(id, status);
        return Result.success("状态调度指令下达成功");
    }

    // 🌟 终极版：站长部署新电桩 (后端自动生成工业级物理编号，坚如磐石)
    @PostMapping("/piles/add")
    public Result<String> addPile(@RequestParam Integer stationId,
                                  @RequestParam Double basePrice) {

        // 🚀 核心架构优化：后端自主生成防重名的物理编号，彻底不再依赖前端传递！
        String autoPileCode = "P" + System.currentTimeMillis();

        // 执行底层插入
        pileMapper.insertPile(autoPileCode, stationId, basePrice);

        System.out.println("🏭 兵工厂发报：新设备 [" + autoPileCode + "] 已成功下线并入网！");
        return Result.success("新设备入网部署成功！设备编号: " + autoPileCode);
    }

    // 🌟 站长拆除废弃充电桩
    @DeleteMapping("/piles/{id}")
    public Result<String> deletePile(@PathVariable Integer id) {
        pileMapper.deleteById(id);
        return Result.success("设备已从物理网段永久移除！");
    }
}
