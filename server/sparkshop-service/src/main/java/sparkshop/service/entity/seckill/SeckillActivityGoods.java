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
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "活动商品实体")
public class SeckillActivityGoods implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "秒杀活动id")
    private Integer activityId;

    @Schema(title = "活动商品规格")
    private String sku;

    @Schema(title = "商品id")
    private Integer goodsId;

    @Schema(title = "规格图片")
    private String image;

    @Schema(title = "商品价格")
    private BigDecimal goodsPrice;

    @Schema(title = "秒杀价格")
    private BigDecimal seckillPrice;

    @Schema(title = "秒杀库存")
    private Integer stock;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}