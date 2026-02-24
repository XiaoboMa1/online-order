// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "订单购物详情表vo")
public class OrderDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @Schema(title = "重新关联前id")
    private Integer oldId;

    @Schema(title = "订单id")
    private Integer orderId;

    @Schema(title = "商品id")
    private Integer goodsId;

    @Schema(title = "商品名称")
    private String goodsName;

    @Schema(title = "单价")
    private BigDecimal price;

    @Schema(title = "商品图片")
    private String logo;

    @Schema(title = "规格id")
    private Integer ruleId;

    @Schema(title = "规格")
    private String rule;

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
    private Integer refundedNum;

    @Schema(title = "用户是否评价 1:未评价 2:已评价")
    private Integer userComments;

    @Schema(title = "评价时间")
    private LocalDateTime userCommentsTime;

    @Schema(title = "结算金额")
    private BigDecimal settleAmount;

    @Schema(title = "申请退款数量")
    private Integer applyRefundNum;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}