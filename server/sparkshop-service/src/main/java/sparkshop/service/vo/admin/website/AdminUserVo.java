// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.website;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "管理员vo")
public class AdminUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "管理员id")
    private Integer id;

    @Schema(title = "管理员登录名")
    private String name;

    @Schema(title = "管理员昵称")
    private String nickname;

    @Schema(title = "角色ID")
    private Integer roleId;

    @Schema(title = "管理员角色")
    private String roleName;

    @Schema(title = "管理员状态")
    private Integer status;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}