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
@Schema(title = "登录返回的用户信息")
public class SystemUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "管理员ID")
    private Integer id;

    @Schema(title = "管理员头像")
    private String avatar;

    @Schema(title = "管理员编码")
    private String code;

    @Schema(title = "角色id")
    private Integer roleId;

    @Schema(title = "管理员名")
    private String userName;
}
