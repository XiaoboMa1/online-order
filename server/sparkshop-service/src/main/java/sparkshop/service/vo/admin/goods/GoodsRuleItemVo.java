// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "商品规格校验器")
public class GoodsRuleItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "规格值")
    private List<String> item;

    @NotEmpty(message = "规格项不能为空")
    @Length(min = 1, max = 30, message = "规格项必须在1~30个字符内")
    @Schema(title = "规格项")
    private String title;
}
