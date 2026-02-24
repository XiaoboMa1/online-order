// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "添加商品分类校验")
public class GoodsCateEditValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "分类id")
    private Integer id;

    @Schema(title = "上级分类")
    private Integer pid;

    @NotEmpty(message = "分类名称不能为空")
    @Length(min = 1, max = 30, message = "分类名称必须在1~30个字符内")
    @Schema(title = "分类名称")
    private String name;

    @Schema(title = "分类图标")
    private GoodsAddValidate.ImageItem icon;

    @Schema(title = "分类大图")
    private GoodsAddValidate.ImageItem bigPic;

    @Schema(title = "分类描述")
    private String desc;

    @Schema(title = "是否推荐")
    private Integer isRecommend;

    @Schema(title = "SEO描述")
    private String seoDesc;

    @Schema(title = "SEO关键词")
    private String seoKeywords;

    @Schema(title = "SEO标题")
    private String seoTitle;

    @Schema(title = "分类副名称")
    private String subName;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "排序值")
    private Integer sort;
}
