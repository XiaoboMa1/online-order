// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "用户分组校验")
public class UserGroupAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "分组名称不能为空")
    @Length(min = 2, max = 20, message = "分组名称必须在2~20个字符内")
    @Schema(title = "分组名称")
    private String name;
}
