// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.website;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "管理员添加实体")
public class AdminUserValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "管理员id")
    private Integer id;

    @Schema(title = "登录名称")
    @NotEmpty(message = "登录名不能为空")
    @Length(min = 3, max = 50, message = "登录名长度在2-50个字符")
    private String name;

    @Schema(title = "昵称")
    @NotEmpty(message = "昵称不能为空")
    @Length(min = 2, max = 50, message = "昵称长度在2-50个字符")
    private String nickname;

    @Schema(title = "密码")
    private String password;

    @Schema(title = "所属角色")
    @Min(value = 1, message = "请选择所属角色")
    private Integer roleId;

    @Schema(title = "状态")
    private Integer status;
}
