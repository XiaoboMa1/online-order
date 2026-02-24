// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.login;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.vo.admin.system.SystemMenuVo;
import sparkshop.service.vo.admin.system.SystemUserVo;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "管理登录返回实体")
public class LoginReturnVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "管理员菜单")
    private List<SystemMenuVo> menu;

    @Schema(title = "登录令牌")
    private String token;

    @Schema(title = "管理员信息")
    private SystemUserVo userInfo;
}