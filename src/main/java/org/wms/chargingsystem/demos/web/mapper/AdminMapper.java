package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.wms.chargingsystem.demos.web.pojo.DashboardVO;

@Mapper
public interface AdminMapper {

    // 🌟 极其清爽！SQL 已经完全交由 XML 图纸去管理了
    DashboardVO getDashboardData();

}
