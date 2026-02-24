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
import java.util.List;

@Data
@Schema(title = "系统菜单vo")
public class SystemMenuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "菜单id")
    private Integer id;

    @Schema(title = "是否是菜单")
    private Integer isMenu;

    @Schema(title = "上级id")
    private Integer pid;

    @Schema(title = "菜单路径")
    private String path;

    @Schema(title = "菜单名")
    private String name;

    @Schema(title = "图标")
    private String icon;

    @Schema(title = "组件")
    private String component;

    @Schema(title = "是否隐藏")
    private Integer hidden;

    @Schema(title = "权限标识")
    private String auth;

    @Schema(title = "菜单meta")
    private MetaVo meta;

    @Schema(title = "排序值")
    private Integer sort;

    @Schema(title = "菜单标识")
    private String type;

    @Schema(title = "子菜单")
    private List<SystemMenuVo> children;
}