package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper {

    // 🌟 极其优雅的注解式 SQL，连 XML 文件都省了！直接硬核插入！
    @Insert("INSERT INTO t_comment (user_id, station_id, content, score) VALUES (#{userId}, #{stationId}, #{content}, #{score})")
    void insertComment(Integer userId, Integer stationId, String content, Integer score);

}
