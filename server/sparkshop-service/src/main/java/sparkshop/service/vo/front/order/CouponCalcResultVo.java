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
@Schema(title = "优惠券计算结果")
public class CouponCalcResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    @Schema(title = "券的类型 1:通用券 2:商品券")
    private Integer type;

    @Schema(title = "关联的商品id")
    private List<Integer> goodsId;
}