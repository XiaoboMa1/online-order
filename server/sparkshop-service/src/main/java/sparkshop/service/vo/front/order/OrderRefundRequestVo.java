// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "申请退款请求参数")
public class OrderRefundRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "退款申请类型 1:仅退款 2:退货退款")
    private Integer refundType;

    @Schema(title = "退款方式 1:整单退 2:退部分")
    private Integer refundWay;

    @Schema(title = "退款件数")
    private Integer refundNum;

    @Schema(title = "申请退款金额")
    private BigDecimal refundPrice;

    @Schema(title = "退款电话")
    private String refundPhone;

    @Schema(title = "申请退款原因")
    private String applyRefundReason;

    @Schema(title = "退款图片，多个用逗号分隔")
    private String refundImg;

    @Schema(title = "备注")
    private String remark;

    @Schema(title = "退款数量数据")
    private List<OrderNumData> orderNumData;

    @Data
    @Schema(title = "订单数量数据")
    public static class OrderNumData implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        
        @Schema(title = "订单详情ID")
        private Integer orderDetailId;
        
        @Schema(title = "退款数量")
        private Integer num;
    }
}