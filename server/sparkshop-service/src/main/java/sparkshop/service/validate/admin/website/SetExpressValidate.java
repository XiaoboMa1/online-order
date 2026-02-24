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

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "物流公司表实体")
public class SetExpressValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "物流公司id")
    private Integer id;

    @Schema(title = "物流公司名称")
    @NotEmpty(message = "物流公司不能为空")
    private String name;

    @Schema(title = "物流公司编码")
    @NotEmpty(message = "物流编码不能为空")
    private String code;

    @Schema(title = "状态 1:显示 2:隐藏")
    private Integer status;
}