// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.goods;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title= "商品分类表实体")
public class GoodsCate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "分类id")
    private Integer id;

    @Schema(title = "父级id")
    private Integer pid;

    @Schema(title = "分类层级")
    private Integer level;

    @Schema(title = "分类名")
    private String name;

    @Schema(title = "分类副标题")
    private String subName;

    @Schema(title = "分类描述")
    @TableField("`desc`")
    private String desc;

    @Schema(title = "icon图标")
    private String icon;

    @Schema(title = "大图")
    private String bigPic;

    @Schema(title = "排序 0-100 值越大越靠前")
    @TableField("`sort`")
    private Integer sort;

    @Schema(title = "是否推荐 1:是 2:否")
    private Integer isRecommend;

    @Schema(title = "是否显示 1:显示 2:不显示")
    private Integer status;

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