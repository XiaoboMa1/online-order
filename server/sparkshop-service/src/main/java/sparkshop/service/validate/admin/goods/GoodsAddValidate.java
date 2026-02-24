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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "商品添加/编辑实体")
public class GoodsAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @Schema(title = "商品类型")
    private Integer type;

    @Schema(title = "商品分类")
    private Integer cateId;

    @Schema(title = "商品名称")
    @NotEmpty(message = "商品名称不能为空")
    @Length(min = 2, max = 100, message = "商品名称应该在2-100个字符")
    private String name;

    @Schema(title = "商品副标题")
    private String subName;

    @Schema(title = "商品单位")
    @Length(min = 1, max = 20, message = "商品单位应该在1-20个字符")
    private String unit;

    @Schema(title = "商品幻灯图片")
    @NotEmpty(message = "商品幻灯图不能为空")
    private List<ImageItem> sliderImage;

    @Schema(title = "是否上架")
    private Integer isShow;

    @Schema(title = "商品规格")
    private Integer spec;

    @Schema(title = "商品售价")
    private BigDecimal price;

    @Schema(title = "商品划线价")
    private BigDecimal originalPrice;

    @Schema(title = "商品成本")
    private BigDecimal costPrice;

    @Schema(title = "商品库存")
    private Integer stock;

    @Schema(title = "商品编码")
    private String spu;

    @Schema(title = "商品重量")
    private BigDecimal weight;

    @Schema(title = "商品体积")
    private BigDecimal volume;

    @Schema(title = "商品规格模板")
    private List<RuleItem> preItem;

    @Schema(title = "商品规格数据")
    private List<RuleValueItem> finalData;

    @Schema(title = "商品详情")
    private String content;

    @Schema(title = "运费方式")
    private Integer freight;

    @Schema(title = "邮费")
    private BigDecimal postage;

    @Schema(title = "运费模板id")
    private Integer shippingTplId;

    @Schema(title = "seo标题")
    private String seoTitle;

    @Schema(title = "seo关键词")
    private String seoKeywords;

    @Schema(title = "seo描述")
    private String seoDesc;

    @Schema(title = "参数模板id")
    private Integer attrTplId;

    @Schema(title = "参数项目")
    private List<String> attrItem;

    @Schema(title = "参数值")
    private List<String> attrValue;

    @Schema(title = "是否热门")
    private Integer isHot;

    @Schema(title = "是否推荐")
    private Integer isRecommend;

    @Schema(title = "是否新品")
    private Integer isNew;

    @Schema(title = "关联标签")
    private String labelId;

    @Data
    @Schema(title = "商品图片对象")
    public static class ImageItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "图片存储类型")
        private String type;

        @Schema(title = "图片地址")
        private String url;

        @Schema(title = "图片相对路径")
        private String path;
    }

    @Data
    @Schema(title = "商品规格模板对象")
    public static class RuleItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格标题")
        private String title;

        @Schema(title = "规格值")
        private List<String> item;
    }

    @Data
    @Schema(title = "商品规格数据对象")
    public static class RuleValueItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格值")
        private List<String> sku;

        @Schema(title = "规格图片")
        private ImageItem image;

        @Schema(title = "商品售价")
        private BigDecimal price;

        @Schema(title = "商品划线价")
        private BigDecimal originalPrice;

        @Schema(title = "商品成本")
        private BigDecimal costPrice;

        @Schema(title = "商品库存")
        private Integer stock;

        @Schema(title = "商品编码")
        private String spu;

        @Schema(title = "商品重量")
        private BigDecimal weight;

        @Schema(title = "商品体积")
        private BigDecimal volume;
    }
}