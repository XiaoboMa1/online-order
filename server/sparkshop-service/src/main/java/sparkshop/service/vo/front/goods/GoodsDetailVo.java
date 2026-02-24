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
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "商品详情Vo")
public class GoodsDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品名称")
    private String name;

    @Schema(title = "规格 1:单规格 2:多规格")
    private Integer spec;

    @Schema(title = "销售价格")
    private String price;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "轮播图")
    private List<String> sliderImage;

    @Schema(title = "库存数")
    private Integer stock;

    @Schema(title = "单位")
    private String unit;

    @Schema(title = "浏览量")
    private Integer views;

    @Schema(title = "划线原价")
    private String originalPrice;

    @Schema(title = "商品类型 1:实物 2:虚拟 3:卡密")
    private Integer type;
}