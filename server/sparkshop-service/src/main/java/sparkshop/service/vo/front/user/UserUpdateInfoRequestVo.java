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
import jakarta.validation.constraints.Size;
import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "更新用户信息请求VO")
public class UserUpdateInfoRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "头像", required = true)
    @NotBlank(message = "头像不能为空")
    private String avatar;

    @Schema(title = "昵称", required = true)
    @NotBlank(message = "昵称不能为空")
    @Size(max = 16, message = "昵称不能大于16个字符")
    private String nickname;
}