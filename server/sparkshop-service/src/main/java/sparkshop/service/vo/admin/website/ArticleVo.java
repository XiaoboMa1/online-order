// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.website;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.entity.article.ArticleCate;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "文章表vo")
public class ArticleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "文章id")
    private Integer id;

    @Schema(title = "文章标题")
    private String title;

    @Schema(title = "文章分类id")
    private Integer cateId;

    @Schema(title = "封面")
    private String img;

    @Schema(title = "文章描述")
    private String desc;

    @Schema(title = "阅读次数")
    private Integer views;

    @Schema(title = "文章内容")
    private String content;

    @Schema(title = "seo标题")
    private String seoTitle;

    @Schema(title = "seo描述")
    private String seoDesc;

    @Schema(title = "seo关键词")
    private String seoKeywords;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(title = "分类信息")
    private ArticleCate cateInfo;
}