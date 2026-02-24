// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.cart;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "购物车表实体")
@TableName("sp_cart")
public class Cart implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(title = "自增id")
    private Integer id;

    @Schema(title = "用户id")
    private Integer userId;

    @Schema(title = "商品id")
    private Integer goodsId;

    @Schema(title = "标题")
    private String title;

    @Schema(title = "封面图片")
    private String images;

    @Schema(title = "原价")
    private BigDecimal originalPrice;

    @Schema(title = "销售价格")
    private BigDecimal price;

    @Schema(title = "购买数量")
    private Integer goodsNum;

    @Schema(title = "总价")
    private BigDecimal totalAmount;

    @Schema(title = "规格id")
    private Integer ruleId;

    @Schema(title = "规格值")
    private String ruleText;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}