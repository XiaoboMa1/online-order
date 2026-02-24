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
@Schema(title = "友链添加实体")
public class WebsiteValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @Schema(title = "名称")
    @NotEmpty(message = "友情链接名称不能为空")
    private String name;

    @Schema(title = "链接地址")
    @NotEmpty(message = "链接地址不能为空")
    private String url;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "跳转方式")
    private Integer target;
}