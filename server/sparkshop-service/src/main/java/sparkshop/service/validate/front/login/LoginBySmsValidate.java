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
@Schema(title = "短信验证码登录实体")
public class LoginBySmsValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "手机号")
    @NotEmpty(message = "手机号不能为空")
    private String phone;

    @Schema(title = "验证码")
    @NotEmpty(message = "验证码不能为空")
    private String code;

    @Schema(title = "登录模式")
    @NotEmpty(message = "登录模式不能为空")
    private String type;
}