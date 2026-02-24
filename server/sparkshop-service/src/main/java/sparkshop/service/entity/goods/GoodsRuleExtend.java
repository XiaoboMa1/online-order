// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.goods;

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
@Schema(title = "商品规格值扩展表实体")
public class GoodsRuleExtend implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "主键id")
    private Integer id;

    @Schema(title = "商品ID")
    private Integer goodsId;

    @Schema(title = "属性索引")
    private String sku;

    @Schema(title = "属性对应的库存")
    private Integer stock;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "属性金额")
    private BigDecimal price;

    @Schema(title = "图片")
    private String image;

    @Schema(title = "唯一值")
    @TableField("`unique`")
    private String unique;

    @Schema(title = "成本价")
    private BigDecimal costPrice;

    @Schema(title = "商品条码")
    private String barCode;

    @Schema(title = "原价")
    private BigDecimal originalPrice;

    @Schema(title = "重量")
    private BigDecimal weight;

    @Schema(title = "体积")
    private BigDecimal volume;

    @Schema(title = "商品编号")
    private String spu;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}