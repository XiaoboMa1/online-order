// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import sparkshop.service.vo.admin.goods.GoodsRuleItemVo;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "商品规格校验器")
public class GoodsRuleTplValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品规格id")
    private Integer id;

    @Schema(title = "商品规格")
    private List<GoodsRuleItemVo> ruleItem;

    @NotEmpty(message = "规格名称不能为空")
    @Length(min = 1, max = 30, message = "规格名称必须在1~30个字符内")
    @Schema(title = "规格名称")
    private String name;
}
