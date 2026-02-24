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
@Schema(title = "商品规格详情响应Vo")
public class GoodsRuleDetailResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "主键id")
    private Integer id;

    @Schema(title = "商品ID")
    private Integer goodsId;

    @Schema(title = "属性索引")
    private String sku;

    @Schema(title = "属性对应的库存")
    private Integer stock;

    @Schema(title = "原价")
    private String originalPrice;

    @Schema(title = "属性金额")
    private String price;

    @Schema(title = "图片")
    private String image;

    @Schema(title = "商品编号")
    private String spu;
}