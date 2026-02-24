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
@Schema(title = "用户订单详情响应参数")
public class UserOrderDetailResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer id;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "支付订单号")
    private String payOrderNo;

    @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
    private Integer type;

    @Schema(title = "订单状态 1:待确认 2:待支付 3:待发货 4:待收货 5:部分发货 6:交易完成 7:已取消 8:已关闭 9:库存不足")
    private Integer status;

    @Schema(title = "支付状态 1:待支付 2:已支付 3:已退款 4:部分退款 5:部分支付 6:支付异常")
    private Integer payStatus;

    @Schema(title = "订单总金额")
    private BigDecimal orderPrice;

    @Schema(title = "实际支付金额")
    private BigDecimal payPrice;

    @Schema(title = "邮费")
    private BigDecimal postage;

    @Schema(title = "实际支付邮费")
    private BigDecimal payPostage;

    @Schema(title = "会员优惠")
    private BigDecimal vipDiscount;

    @Schema(title = "优惠券累计抵扣金额")
    private BigDecimal couponAmount;

    @Schema(title = "支付方式 1:微信 2:支付宝 3:余额")
    private Integer payWay;

    @Schema(title = "订单商品数量")
    private Integer totalNum;

    @Schema(title = "用户备注")
    private String remark;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "支付时间")
    private LocalDateTime payTime;

    @Schema(title = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(title = "收货时间")
    private LocalDateTime receivedTime;

    @Schema(title = "取消时间")
    private LocalDateTime cancelTime;

    @Schema(title = "用户是否评价 1:未评价 2:已评价")
    private Integer userComments;

    @Schema(title = "退款状态 1:未退款 2:审批中 3:不可退款")
    private Integer refundStatus;

    @Schema(title = "已退款金额")
    private BigDecimal refundedPrice;

    @Schema(title = "已退款数量")
    private Integer refundedNum;

    @Schema(title = "快递名称")
    private String deliveryName;

    @Schema(title = "快递编号")
    private String deliveryCode;

    @Schema(title = "快递单号")
    private String deliveryNo;

    @Schema(title = "订单商品列表")
    private List<OrderDetailVo> detail;

    @Schema(title = "订单地址信息")
    private OrderAddressVo address;

    @Schema(title = "是否显示退款")
    private boolean showCancel;

    @Schema(title = "状态描述")
    private String statusTxt;

    @Schema(title = "支付状态描述")
    private String payStatusTxt;

    @Data
    @Schema(title = "订单商品详情")
    public static class OrderDetailVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "详情id")
        private Integer id;

        @Schema(title = "商品ID")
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

        @Schema(title = "均摊优惠券金额")
        private BigDecimal couponAmount;

        @Schema(title = "均摊的会员优惠")
        private BigDecimal vipDiscount;

        @Schema(title = "退款状态 1:未退款 2:已退款")
        private Integer refundedFlag;

        @Schema(title = "已退款金额")
        private BigDecimal refundedPrice;

        @Schema(title = "已退款数量")
        private BigDecimal refundedNum;

        @Schema(title = "用户是否评价 1:未评价 2:已评价")
        private Integer userComments;

        @Schema(title = "评价时间")
        private LocalDateTime userCommentsTime;
    }

    @Data
    @Schema(title = "订单地址信息")
    public static class OrderAddressVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "收货人")
        private String userName;

        @Schema(title = "手机号")
        private String phone;

        @Schema(title = "收件省份")
        private String province;

        @Schema(title = "收件城市")
        private String city;

        @Schema(title = "收货人所在区")
        private String county;

        @Schema(title = "收货人详细地址")
        private String detail;

        @Schema(title = "邮编")
        private Integer postCode;
    }
}