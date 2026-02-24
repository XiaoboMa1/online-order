// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "登录参数实体")
public class LoginValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "账号不能为空")
    @Length(min = 2, max = 20, message = "账号或密码错误")
    @Schema(title = "登录账号")
    private String username;

    @NotEmpty(message = "密码不能为空")
    @Length(min = 4, max = 64, message = "账号或密码错误")
    @Schema(title = "登录密码")
    private String password;

    @NotEmpty(message = "验证码不能为空")
    @Length(min = 4, max = 4, message = "验证码不能为空")
    @Schema(title = "验证码")
    private String captcha;

    @NotEmpty(message = "验证码错误")
    @Schema(title = "验证码key")
    private String key;
}
