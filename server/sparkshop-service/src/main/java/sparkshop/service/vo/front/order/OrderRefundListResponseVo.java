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
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(title = "退款列表响应参数")
public class OrderRefundListResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "退款ID")
    private Integer id;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "退款订单号")
    private String refundOrderNo;

    @Schema(title = "退款申请类型 1:仅退款 2:退货退款")
    private Integer refundType;

    @Schema(title = "退款方式 1:整单退 2:退部分")
    private Integer refundWay;

    @Schema(title = "退款件数")
    private Integer refundNum;

    @Schema(title = "申请退款金额")
    private BigDecimal refundPrice;

    @Schema(title = "已退款金额")
    private BigDecimal refundedPrice;

    @Schema(title = "申请退款原因")
    private String applyRefundReason;

    @Schema(title = "退款图片")
    private String refundImg;

    @Schema(title = "状态 1:待商家确认 2:通过 3:拒绝 4:取消")
    private Integer status;

    @Schema(title = "状态文本")
    private String statusTxt;

    @Schema(title = "步骤号")
    private Integer step;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "商品列表")
    private List<OrderDetailVo> goodsList;

    @Data
    @Schema(title = "订单商品信息")
    public static class OrderDetailVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品ID")
        private Integer id;

        @Schema(title = "商品名称")
        private String goodsName;

        @Schema(title = "商品图片")
        private String logo;

        @Schema(title = "规格")
        private String rule;

        @Schema(title = "商品单价")
        private BigDecimal price;

        @Schema(title = "购买数量")
        private Integer cartNum;

        @Schema(title = "申请退款数量")
        private Integer applyRefundNum;
    }
}