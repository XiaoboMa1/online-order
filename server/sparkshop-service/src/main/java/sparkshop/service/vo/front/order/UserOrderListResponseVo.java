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
@Schema(title = "用户订单列表响应参数")
public class UserOrderListResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer id;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
    private Integer type;

    @Schema(title = "订单状态 1:待确认 2:待支付 3:待发货 4:待收货 5:部分发货 6:交易完成 7:已取消 8:已关闭 9:库存不足")
    private Integer status;

    @Schema(title = "支付状态 1:待支付 2:已支付 3:已退款 4:部分退款 5:部分支付 6:支付异常")
    private Integer payStatus;

    @Schema(title = "实际支付金额")
    private BigDecimal payPrice;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "用户是否评价 1:未评价 2:已评价")
    private Integer userComments;

    @Schema(title = "退款状态 1:未退款 2:审批中 3:不可退款")
    private Integer refundStatus;

    @Schema(title = "状态文本")
    private String statusTxt;

    @Schema(title = "支付方式文本")
    private String payTxt;

    @Schema(title = "商品类型")
    private Integer goodsType;

    @Schema(title = "退款信息")
    private Object refund;

    @Schema(title = "订单商品列表")
    private List<OrderDetailVo> orderDetailList;

    @Data
    @Schema(title = "订单商品详情")
    public static class OrderDetailVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "详情id")
        private Integer id;

        @Schema(title = "商品id")
        private Integer goodsId;

        @Schema(title = "商品名称")
        private String goodsName;

        @Schema(title = "商品图片")
        private String logo;

        @Schema(title = "规格ID")
        private Integer ruleId;

        @Schema(title = "规格")
        private String rule;

        @Schema(title = "单价")
        private BigDecimal price;

        @Schema(title = "数量")
        private Integer cartNum;

        @Schema(title = "申请退款数量")
        private Integer applyRefundNum;
    }
}