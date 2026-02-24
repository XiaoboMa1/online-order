// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商品规格扩展Vo")
public class GoodsRuleExtendVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "属性索引")
    private String sku;

    @Schema(title = "属性对应的库存")
    private Integer stock;

    @Schema(title = "属性金额")
    private String price;

    @Schema(title = "图片")
    private String image;

    @Schema(title = "原价")
    private String originalPrice;
}