// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.seckill;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "限时秒杀活动实体")
public class SeckillActivity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "主键id")
    private Integer id;

    @Schema(title = "商品的id")
    private Integer goodsId;

    @Schema(title = "商品规格 1:单规格 2:多规格")
    private Integer goodsRule;

    @Schema(title = "秒杀商品主图")
    private String pic;

    @Schema(title = "活动商品名称")
    private String name;

    @Schema(title = "活动描述")
    @TableField("`desc`")
    private String desc;

    @Schema(title = "活动开始时间")
    private LocalDateTime startTime;

    @Schema(title = "活动结束时间")
    private LocalDateTime endTime;

    @Schema(title = "原价格")
    private BigDecimal originalPrice;

    @Schema(title = "秒杀价格")
    private BigDecimal seckillPrice;

    @Schema(title = "秒杀限量库存")
    private Integer stock;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "活动时间段id")
    private Integer seckillTimeId;

    @Schema(title = "累计购买数量")
    private Integer totalBuyNum;

    @Schema(title = "一次秒杀活动购买数量")
    private Integer onceBuyNum;

    @Schema(title = "秒杀的商品规格")
    private String seckillGoodsRule;

    @Schema(title = "活动状态 1:未开始 2:进行中 3:已结束")
    private Integer status;

    @Schema(title = "是否开启")
    private Integer isOpen;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}