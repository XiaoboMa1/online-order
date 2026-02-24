// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 短信发送请求VO
 */
@Data
@Schema(title = "短信发送请求")
public class SmsRequestVo {

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(title = "手机号", example = "15695212893")
    private String phone;

    @NotBlank(message = "短信类型不能为空")
    @Schema(title = "短信类型", example = "login_sms_code", description = "login_sms_code:登录验证码, reg_sms_code:注册验证码, forget_sms_code:找回密码验证码, bind_sms_code:绑定手机验证码")
    private String type;
}