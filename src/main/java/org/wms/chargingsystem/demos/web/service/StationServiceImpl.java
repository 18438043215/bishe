package org.wms.chargingsystem.demos.web.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.wms.chargingsystem.demos.web.mapper.StationMapper;
import org.wms.chargingsystem.demos.web.pojo.Station;
import org.wms.chargingsystem.demos.web.pojo.StationVO;

import java.util.List;
import java.util.concurrent.TimeUnit;

// 🌟 @Service 告诉 Spring 这是一个业务员，赶紧招进公司！
@Service
public class StationServiceImpl implements StationService {

    // 🌟 @Autowired 让 Spring 把我们刚写好的仓管员(Mapper)分配给这个业务员
    @Autowired
    private StationMapper stationMapper;

    @Override
    public List<Station> selectAllStations() {
        // 让仓管员去图纸库里拿数据
        return stationMapper.selectAllStations();
    }
    // ... 保持类里原有的 getAllStations 方法不动，在下面新增：

    // 🌟 注入 Redis 终极武器
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 🌟 注入 JSON 转换器 (把 Java 对象和字符串互相转换)
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<org.wms.chargingsystem.demos.web.pojo.StationVO> getNearbyStations(Double userLng, Double userLat) {
        // 1. 制造一个极其精准的 Redis 钥匙 (以坐标为名字)
        String redisKey = "stations:nearby:" + userLng + ":" + userLat;

        try {
            // 2. 【第一道防线】：去 Redis 内存里找！
            String cachedData = stringRedisTemplate.opsForValue().get(redisKey);

            if (cachedData != null) {
                // 💥 缓存命中！直接把字符串转回 List，极其提速，根本不碰 MySQL！
                System.out.println("⚡️ 触发 Redis 缓存秒回！没有查询数据库！");
                return objectMapper.readValue(cachedData, new TypeReference<List<StationVO>>() {});
            }

            // 3. 【缓存未命中】：老老实实去呼叫 MySQL 仓管员算距离
            System.out.println("🐢 缓存未命中，正在查询 MySQL 数据库...");
            List<org.wms.chargingsystem.demos.web.pojo.StationVO> list = stationMapper.selectNearbyStations(userLng, userLat);

            // 4. 【回填缓存】：把刚查出来的数据变身成 JSON 字符串，塞进 Redis！
            // 并且设置 60 秒的过期时间（大厂真实做法，保证数据能定期刷新）
            if (list != null && !list.isEmpty()) {
                String jsonStr = objectMapper.writeValueAsString(list);
                stringRedisTemplate.opsForValue().set(redisKey, jsonStr, 60, TimeUnit.SECONDS);
            }

            return list;

        } catch (Exception e) {
            // 防御性编程：万一 Redis 宕机了，绝不能影响正常业务，直接降级去查数据库
            e.printStackTrace();
            return stationMapper.selectNearbyStations(userLng, userLat);
        }
    }
}
