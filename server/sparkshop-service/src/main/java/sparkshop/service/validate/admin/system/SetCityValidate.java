// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "城市数据vo")
public class SetCityValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "地区id")
    private Integer id;

    @Schema(title = "地区名称")
    @NotEmpty(message = "地区名称不能为空")
    private String name;

    @Schema(title = "地区pid")
    private Integer pid;

    @Schema(title = "地区等级")
    private Integer level;

    @Schema(title = "是否显示")
    private Integer isShow;
}