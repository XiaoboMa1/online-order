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
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "管理员角色添加实体")
public class AdminRoleValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "角色id")
    private Integer id;

    @NotEmpty(message = "角色名不能为空")
    @Length(min = 2, max = 50, message = "名称长度在2-50之间")
    @Schema(title = "角色名称")
    private String name;

    @NotEmpty(message = "请分配权限")
    @Schema(title = "权限节点")
    private String roleNode;

    @Schema(title = "状态")
    private Integer status;
}