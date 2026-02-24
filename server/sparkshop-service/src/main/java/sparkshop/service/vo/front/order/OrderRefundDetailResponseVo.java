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
import java.util.Map;

@Data
@Schema(title = "退款详情响应参数")
public class OrderRefundDetailResponseVo implements Serializable {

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

    @Schema(title = "退款电话")
    private String refundPhone;

    @Schema(title = "退货快递单号")
    private String refundExpress;

    @Schema(title = "退货快递名称")
    private String refundExpressName;

    @Schema(title = "申请退款原因")
    private String applyRefundReason;

    @Schema(title = "退款图片")
    private String refundImg;

    @Schema(title = "不同意退款的原因")
    private String unrefundReason;

    @Schema(title = "备注")
    private String remark;

    @Schema(title = "处理时间")
    private LocalDateTime refundedTime;

    @Schema(title = "状态 1:待商家确认 2:通过 3:拒绝 4:取消")
    private Integer status;

    @Schema(title = "步骤号")
    private Integer step;

    @Schema(title = "第三方支付返回信息")
    private String thirdReturnMsg;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;

    @Schema(title = "订单信息")
    private OrderInfoVo orderInfo;

    @Schema(title = "订单商品列表")
    private List<OrderDetailVo> orderDetail;

    @Schema(title = "订单价格")
    private BigDecimal orderPrice;

    @Schema(title = "退货地址配置")
    private Map<String, String> refundAddress;

    @Data
    @Schema(title = "订单信息")
    public static class OrderInfoVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "订单ID")
        private Integer id;

        @Schema(title = "订单号")
        private String orderNo;

        @Schema(title = "支付状态文本")
        private String payStatus;

        @Schema(title = "支付方式文本")
        private String payWay;

        @Schema(title = "订单地址")
        private OrderAddressVo address;
    }

    @Data
    @Schema(title = "订单地址信息")
    public static class OrderAddressVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "收货人姓名")
        private String name;

        @Schema(title = "收货人电话")
        private String phone;

        @Schema(title = "省份")
        private String province;

        @Schema(title = "城市")
        private String city;

        @Schema(title = "区县")
        private String county;

        @Schema(title = "详细地址")
        private String detail;
    }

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