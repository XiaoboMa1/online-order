// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "优惠券商品Vo")
public class GoodsCouponVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "ID")
    private Integer id;

    @Schema(title =  "商品名")
    private String name;

    @Schema(title =  "商品价格")
    private BigDecimal price;
}
