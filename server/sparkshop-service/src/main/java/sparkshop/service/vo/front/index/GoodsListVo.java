// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.index;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "首页商品数据Vo")
public class GoodsListVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品id")
    private Integer id;

    @Schema(title = "商品名称")
    private String name;

    @Schema(title = "商品价格")
    private BigDecimal price;

    @Schema(title = "商品原始价格")
    private BigDecimal originalPrice;

    @Schema(title = "商品图片")
    private String sliderImage;

    @Schema(title = "商品主图")
    private String pic;

    @Schema(title = "销量")
    private Integer sales;
}
