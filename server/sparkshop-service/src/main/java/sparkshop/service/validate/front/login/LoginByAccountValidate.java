// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.front.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "账号登录验证实体")
public class LoginByAccountValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "手机号")
    @NotEmpty(message = "手机号不能为空")
    private String phone;

    @Schema(title = "密码")
    @NotEmpty(message = "密码不能为空")
    private String password;
}