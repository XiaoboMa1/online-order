// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商品分类vo")
public class GoodsCategoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "ID")
    private Integer id;

    @Schema(title = "父分类")
    private Integer pid;

    @Schema(title = "分类名称")
    private String name;

    @Schema(title = "分类图标")
    private String icon;

    @Schema(title = "分类等级")
    private Integer level;
}
