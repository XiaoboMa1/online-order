// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "秒杀列表返回VO")
public class SeckillListVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "开始小时")
    private Integer startHour;

    @Schema(title = "当前活动索引")
    private Integer active;

    @Schema(title = "结束时间")
    private String endHour;

    @Schema(title = "秒杀商品列表")
    private List<SeckillItemVo> list;

    @Schema(title = "时间线")
    private List<TimeLineVo> timeLine;

    @Data
    @Schema(title = "秒杀商品项")
    public static class SeckillItemVo implements Serializable {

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

        @Schema(title = "活动状态 1:未开始 2:进行中 3:已结束")
        private Integer status;
    }

    @Data
    @Schema(title = "时间线项")
    public static class TimeLineVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "开始小时")
        private String startHour;

        @Schema(title = "状态 1:未开始 2:进行中 3:已结束")
        private Integer status;
    }
}