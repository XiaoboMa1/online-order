// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.website;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "菜单添加实体")
public class AdminNodeValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "菜单id")
    private Integer id;

    @Schema(title = "菜单名称")
    private String name;

    @Schema(title = "父id")
    private Integer pid;

    @Schema(title = "权限路径")
    private String auth;

    @Schema(title = "组件路径")
    private String component;

    @Schema(title = "是否隐藏")
    private Integer hidden;

    @Schema(title = "菜单路径")
    private String path;

    @Schema(title = "菜单图标")
    private String icon;

    @Schema(title = "是否菜单")
    private Integer idMenu;

    @Schema(title = "排序")
    private Integer sort;

    @Schema(title = "菜单类型")
    private String type;
}