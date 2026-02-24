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
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "文章验证")
public class ArticleValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @NotEmpty(message = "文章标题不能为空")
    @Length(min = 1, max = 20, message = "文章标题必须在1~20个字符内")
    @Schema(title = "文章标题")
    private String title;

    @Schema(title = "分类id")
    private Integer cateId;

    @NotEmpty(message = "文章描述不能为空")
    @Length(min = 1, max = 55, message = "文章描述必须在1~55个字符内")
    @Schema(title = "文章描述")
    private String desc;

    @Schema(title = "封面")
    private GoodsAddValidate.ImageItem img;

    @NotEmpty(message = "内容不能为空")
    @Min(value = 1, message = "文章内容至少1个字符")
    @Schema(title = "内容")
    private String content;

    @Schema(title = "seo标题")
    private String seoTitle;

    @Schema(title = "seo描述")
    private String seoDesc;

    @Schema(title = "seo关键词")
    private String seoKeywords;
}
