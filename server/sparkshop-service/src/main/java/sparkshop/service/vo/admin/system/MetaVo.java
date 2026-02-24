// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "菜单meta")
public class MetaVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "是否隐藏")
    private boolean hidden;

    @Schema(title = "图标")
    private String icon;

    @Schema(title = "标题")
    private String title;

    @Schema(title = "类型")
    private String type;
}
