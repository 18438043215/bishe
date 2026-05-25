package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wms.chargingsystem.demos.web.mapper.CommentMapper;
import org.wms.chargingsystem.demos.web.pojo.Result;
import org.wms.chargingsystem.demos.web.utils.JwtUtil;
import java.util.Map;

@RestController
public class CommentController {

    @Autowired
    private CommentMapper commentMapper; // 记得建这个 Mapper

    // 🌟 车主提交评价
    @PostMapping("/comments/add")
    public Result<String> addComment(@RequestHeader("Authorization") String token,
                                     Integer stationId,
                                     String content,
                                     Integer score) {
        // 读心术：提取车主身份
        Map<String, Object> claims = JwtUtil.parseToken(token);
        Integer userId = (Integer) claims.get("userId");

        // 对应的 SQL: INSERT INTO t_comment (user_id, station_id, content, score) VALUES (...)
        commentMapper.insertComment(userId, stationId, content, score);
        return Result.success("感谢您的评价！");
    }
}
