// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "修改密码请求VO")
public class UserChangePasswordRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "旧密码", required = true)
    @NotBlank(message = "请输入旧密码")
    private String oldPwd;

    @Schema(title = "新密码", required = true)
    @NotBlank(message = "请输入新密码")
    private String newPwd;

    @Schema(title = "确认密码", required = true)
    @NotBlank(message = "请再次输入密码")
    private String rePwd;
}