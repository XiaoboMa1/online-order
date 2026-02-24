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
@Schema(title = "微信登录验证实体")
public class LoginByWechatValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "微信登录code")
    @NotEmpty(message = "微信登录code不能为空")
    private String loginCode;

    @Schema(title = "分销id")
    private String spId;
}