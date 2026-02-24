// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.article;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "文章表实体")
public class Article implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "文章id")
    private Integer id;

    @Schema(title = "文章标题")
    private String title;

    @Schema(title = "文章分类id")
    private Integer cateId;

    @Schema(title = "封面")
    private String img;

    @Schema(title = "文章描述")
    @TableField("`desc`")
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

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}