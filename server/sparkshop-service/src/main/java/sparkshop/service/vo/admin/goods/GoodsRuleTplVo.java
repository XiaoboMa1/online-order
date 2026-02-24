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
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商品规格vo")
public class GoodsRuleTplVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品规格id")
    private Integer id;

    @Schema(title = "规则名")
    private String name;

    @Schema(title = "规则值")
    private String value;

    @Schema(title = "规格组合值")
    private String item;

    @Schema(title = "规格标题")
    private String title;
}
