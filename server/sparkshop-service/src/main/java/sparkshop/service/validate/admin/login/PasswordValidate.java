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
@Schema(title = "密码重置实体")
public class PasswordValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "旧密码不能为空")
    @Length(min = 4, max = 64)
    @Schema(title = "旧密码")
    private String oldPwd;

    @NotEmpty(message = "新密码不能为空")
    @Length(min = 4, max = 64)
    @Schema(title = "新密码")
    private String newPwd;
}
