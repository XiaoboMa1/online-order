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
@Schema(title = "订单试算响应参数")
public class OrderTrailResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品数量")
    private Integer count;

    @Schema(title = "总价格")
    private BigDecimal totalPrice;

    @Schema(title = "优惠券金额")
    private BigDecimal coupon;

    @Schema(title = "优惠券类型 1:通用券 2:商品券")
    private Integer couponType;

    @Schema(title = "优惠券适用商品ID")
    private List<Integer> couponGoodsIds;

    @Schema(title = "运费")
    private BigDecimal postage;

    @Schema(title = "VIP折扣")
    private BigDecimal vipDiscount;

    @Schema(title = "实际支付金额")
    private BigDecimal realPay;

    @Schema(title = "用户余额")
    private BigDecimal userBalance;
}