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
@Schema(title = "秒杀首页数据Vo")
public class SeckillHomeDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "秒杀商品列表")
    private List<SeckillGoodsVo> list;

    @Schema(title = "当前秒杀时段")
    private Integer seckillHour;

    @Schema(title = "持续时长")
    private Integer continueHour;

    @Schema(title = "距离结束还剩多少秒")
    private Long leftSeconds;

    @Data
    @Schema(title = "秒杀商品Vo")
    public static class SeckillGoodsVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "活动ID")
        private Integer id;

        @Schema(title = "商品ID")
        private Integer goodsId;

        @Schema(title = "商品规格 1:单规格 2:多规格")
        private Integer goodsRule;

        @Schema(title = "商品图片")
        private String pic;

        @Schema(title = "商品名称")
        private String name;

        @Schema(title = "原价")
        private BigDecimal originalPrice;

        @Schema(title = "秒杀价")
        private BigDecimal seckillPrice;

        @Schema(title = "库存")
        private Integer stock;

        @Schema(title = "销量")
        private Integer sales;
    }
}