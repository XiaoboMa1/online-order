// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "秒杀试算请求Vo")
public class SeckillTrailRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品列表")
    private List<GoodsVo> goods;

    @Schema(title = "支付方式")
    private String payWay;

    @Schema(title = "优惠券ID")
    private Integer coupon;

    @Schema(title = "地址ID")
    private Integer addressId;

    @Schema(title = "购物车ID")
    private String cartId;

    @Schema(title = "订单类型")
    private Integer orderType;

    @Schema(title = "备注")
    private String remark;

    @Schema(title = "平台")
    private String platform;

    @Data
    @Schema(title = "商品Vo")
    public static class GoodsVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品ID")
        private Integer id;

        @Schema(title = "购买数量")
        private Integer num;

        @Schema(title = "规格SKU")
        private String rule;
    }
}