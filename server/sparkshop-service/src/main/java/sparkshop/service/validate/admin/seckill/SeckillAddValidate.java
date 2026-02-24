// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "添加秒杀活动校验")
public class SeckillAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "活动日期")
    private List<String> activityTime;

    @Schema(title = "活动描述")
    private String desc;

    @Schema(title = "选择的规格数据")
    private List<FinalItem> finalData;

    @Schema(title = "商品id")
    private Integer goodsId;

    @Schema(title = "原始价格")
    private BigDecimal goodsPrice;

    @Schema(title = "规格类型")
    private Integer goodsRule;

    @Schema(title = "商品库存")
    private Integer goodsStock;

    @Schema(title = "是否开启")
    private Integer isOpen;

    @Schema(title = "活动名称")
    @NotEmpty(message = "活动名称不能为空")
    private String name;

    @Schema(title = "单次购买数量")
    private Integer onceBuyNum;

    @Schema(title = "商品图")
    private String pic;

    @Schema(title = "商品规格")
    private List<GoodsAddValidate.RuleItem> rule;

    @Schema(title = "秒杀价格")
    private BigDecimal seckillPrice;

    @Schema(title = "秒杀时间id")
    private Integer seckillTimeId;

    @Schema(title = "秒杀库存")
    private Integer stock;

    @Schema(title = "累计购买数量")
    private Integer totalBuyNum;

    @Data
    @Schema(title = "商品规格")
    public static class FinalItem implements Serializable{

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品id")
        private Integer goodsId;

        @Schema(title = "商品价格")
        private BigDecimal goodsPrice;

        @Schema(title = "商品库存")
        private Integer goodsStock;

        @Schema(title = "商品图片")
        private String image;

        @Schema(title = "秒杀价格")
        private BigDecimal seckillPrice;

        @Schema(title = "规格")
        private List<String> sku;

        @Schema(title = "库存")
        private Integer stock;
    }
}
