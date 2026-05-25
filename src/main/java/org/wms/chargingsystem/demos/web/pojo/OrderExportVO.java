package org.wms.chargingsystem.demos.web.pojo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import java.util.Date;

public class OrderExportVO {

    @ExcelProperty("订单编号")
    @ColumnWidth(20)
    private Integer orderId;

    @ExcelProperty("车主ID")
    @ColumnWidth(15)
    private Integer userId;

    @ExcelProperty("充电桩编号")
    @ColumnWidth(20)
    private Integer pileId;

    @ExcelProperty("订单总金额(元)")
    @ColumnWidth(20)
    private Double totalFee;

    @ExcelProperty("开始接入时间")
    @ColumnWidth(25)
    private Date startTime;

    @ExcelProperty("结束拔枪时间")
    @ColumnWidth(25)
    private Date endTime;

    @ExcelProperty("订单状态(1:充电中 2:已完成)")
    @ColumnWidth(25)
    private Integer status;

    // 🚀 请务必用 IDEA 快捷键 (Alt+Insert) 生成所有字段的 Getter 和 Setter 方法！
    // ...
}
