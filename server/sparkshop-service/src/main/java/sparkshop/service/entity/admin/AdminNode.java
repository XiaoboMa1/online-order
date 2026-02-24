// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "节点表实体")
public class AdminNode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "节点id")
    private Integer id;

    @Schema(title = "所属节点")
    private Integer pid;

    @Schema(title = "菜单类型")
    private String type;

    @Schema(title = "节点名称")
    private String name;

    @Schema(title = "节点路径")
    private String path;

    @Schema(title = "节点图标")
    private String icon;

    @Schema(title = "权限")
    private String auth;

    @Schema(title = "组件地址")
    private String component;

    @Schema(title = "是否是菜单项 1 不是 2 是")
    private Integer isMenu;

    @Schema(title = "是否隐藏 1:隐藏 2:不隐藏")
    private Integer hidden;

    @Schema(title = "排序，值越大越靠前")
    private Integer sort;

    @Schema(title = "节点状态 1:正常 2:禁用")
    private Integer status;

    @Schema(title = "添加时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}