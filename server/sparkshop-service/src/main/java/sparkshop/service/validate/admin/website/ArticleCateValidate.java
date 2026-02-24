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
@Schema(title = "文章分类添加实体")
public class ArticleCateValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "文章分类id")
    private Integer id;

    @Schema(title = "文章分类名称")
    @NotEmpty(message = "分类名称不能为空")
    @Length(min = 2, max = 20, message = "分类名称要在2-20个字符")
    private String name;

    @Schema(title = "文章分类状态")
    private Integer status;
}
