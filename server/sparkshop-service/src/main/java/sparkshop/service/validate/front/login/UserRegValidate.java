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
@Schema(title = "用户注册验证实体")
public class UserRegValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "手机号")
    @NotEmpty(message = "手机号不能为空")
    private String phone;

    @Schema(title = "验证码")
    @NotEmpty(message = "验证码不能为空")
    private String code;

    @Schema(title = "密码")
    @NotEmpty(message = "密码不能为空")
    private String password;

    @Schema(title = "注册类型")
    @NotEmpty(message = "注册类型不能为空")
    private String type;

    @Schema(title = "推广人ID")
    private String spId;
}