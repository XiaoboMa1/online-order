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
import jakarta.validation.constraints.Pattern;
import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "修改手机号请求VO")
public class UserChangePhoneRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "原手机号", required = true)
    @NotBlank(message = "原手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "原手机号格式不正确")
    private String oldPhone;

    @Schema(title = "新手机号", required = true)
    @NotBlank(message = "新手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "新手机号格式不正确")
    private String newPhone;

    @Schema(title = "验证码", required = true)
    @NotBlank(message = "验证码不能为空")
    private String code;

    @Schema(title = "验证码类型", required = true, example = "bind_sms_code")
    @NotBlank(message = "验证码类型不能为空")
    private String type;
}