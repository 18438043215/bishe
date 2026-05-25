package org.wms.chargingsystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.pojo.Pile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
class ChargingSystemApplicationTests {

    // 🌟 1. 霸道总裁强行征用：把咱们刚写好的充电桩仓管员调遣到测试基地来！
    @Autowired
    private PileMapper pileMapper;

    // 🌟 2. 编写测试任务：方法头上加 @Test，代表这是一个可以独立运行的演习任务
    @Test
    void testSelectPiles() {
        System.out.println("========== 演习开始：查询 ID 为 1 的站点下的充电桩 ==========");

        // 呼叫仓管员，传入站点的 ID：1
        List<Pile> piles = pileMapper.selectPilesByStationId(1);

        // 打印汇报战果
        System.out.println("报告老板！一共查到了 " + piles.size() + " 根充电桩！");

        for (Pile pile : piles) {
            System.out.println("👉 充电桩编号：" + pile.getPileCode() + "，当前单价：" + pile.getCurrentPrice() + "元/度");
        }

        System.out.println("========== 演习结束 ==========");
    }
    @Test
    void testJwtMagic() {
        System.out.println("========== 准备给张三颁发 VIP 手环 ==========");

        // 1. 准备要写进手环的信息
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", 999);
        claims.put("username", "张三");

        // 2. 呼叫门卫大爷，生成令牌！
        String token = org.wms.chargingsystem.demos.web.utils.JwtUtil.genToken(claims);
        System.out.println("生成的长串手环凭证是：\n" + token);

        System.out.println("\n========== 车主拿着手环来扫码充电了 ==========");

        // 3. 门卫大爷验明正身，提取信息
        Map<String, Object> parsedInfo = org.wms.chargingsystem.demos.web.utils.JwtUtil.parseToken(token);
        System.out.println("手环验证成功！提取出的绝密信息是：");
        System.out.println("车主ID: " + parsedInfo.get("userId"));
        System.out.println("车主姓名: " + parsedInfo.get("username"));
    }
}
