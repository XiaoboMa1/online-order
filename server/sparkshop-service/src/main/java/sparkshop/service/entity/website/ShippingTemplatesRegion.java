// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.website;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "运费模板指定城市运费表实体")
public class ShippingTemplatesRegion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "编号")
    private Integer id;

    @Schema(title = "省ID")
    private Integer provinceId;

    @Schema(title = "模板ID")
    private Integer tplId;

    @Schema(title = "城市ID")
    private Integer cityId;

    @Schema(title = "首件")
    private BigDecimal first;

    @Schema(title = "首件运费")
    private BigDecimal firstPrice;

    @Schema(title = "续件")
    @TableField("`continue`")
    private BigDecimal continueNum;

    @Schema(title = "续件运费")
    private BigDecimal continuePrice;

    @Schema(title = "计费方式 1:按重量 2:按件数  3:按体积")
    private Integer type;

    @Schema(title = "分组标识")
    private String uniqid;
}