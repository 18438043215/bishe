package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.wms.chargingsystem.demos.web.pojo.PriceRule;

import java.util.List;

@Mapper
public interface PriceRuleMapper {

    // 🚀 一条 SQL 捞出所有计费时段规则
    @Select("SELECT id, start_time as startTime, end_time as endTime, period_type as periodType, elec_price as elecPrice, service_price as servicePrice FROM t_price_rule")
    List<PriceRule> getAllRules();
}
