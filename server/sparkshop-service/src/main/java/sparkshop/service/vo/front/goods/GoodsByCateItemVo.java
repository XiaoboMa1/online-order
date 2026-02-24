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
@Schema(title = "分类商品项")
public class GoodsByCateItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品ID")
    private Integer id;

    @Schema(title = "商品名称")
    private String name;

    @Schema(title = "轮播图")
    private String sliderImage;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "价格")
    private String price;

    @Schema(title = "原价")
    private String originalPrice;
}
