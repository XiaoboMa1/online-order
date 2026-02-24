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
import java.util.List;

@Data
@Schema(title = "商品分类vo")
public class GoodsCateSimpleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "分类id")
    private Integer id;

    @Schema(title = "父级id")
    private Integer pid;

    @Schema(title = "分类名")
    private String name;

    @Schema(title = "子分类")
    private List<GoodsCateSimpleVo> children;
}
