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
import java.util.List;

@Data
@Schema(title = "秒杀详情Vo")
public class SeckillDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品详情内容")
    private String content;

    @Schema(title = "商品规格信息")
    private List<SeckillGoodsRuleVo> goodsRuleMap;

    @Schema(title = "活动信息")
    private ActivityVo activity;

    @Schema(title = "商品规格")
    private GoodsRuleVo goodsRule;

    @Data
    @Schema(title = "秒杀商品规格Vo")
    public static class SeckillGoodsRuleVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品价格")
        private BigDecimal goodsPrice;

        @Schema(title = "规格图片")
        private String image;

        @Schema(title = "销量")
        private Integer sales;

        @Schema(title = "秒杀价格")
        private BigDecimal seckillPrice;

        @Schema(title = "规格SKU")
        private String sku;

        @Schema(title = "库存")
        private Integer stock;
    }

    @Data
    @Schema(title = "活动信息Vo")
    public static class ActivityVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品ID")
        private Integer goodsId;

        @Schema(title = "库存")
        private Integer stock;

        @Schema(title = "销量")
        private Integer sales;

        @Schema(title = "规格类型 1:单规格 2:多规格")
        private Integer spec;

        @Schema(title = "商品名称")
        private String name;

        @Schema(title = "一次购买数量限制")
        private Integer onceBuyNum;
    }

    @Data
    @Schema(title = "商品规格Vo")
    public static class GoodsRuleVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格规则")
        private List<RuleItemVo> rule;
    }

    @Data
    @Schema(title = "规则项Vo")
    public static class RuleItemVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规则名称")
        private String title;

        @Schema(title = "规则项")
        private List<String> item;
    }
}