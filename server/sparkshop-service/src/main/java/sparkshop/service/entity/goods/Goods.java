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
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "商品表实体")
public class Goods implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "商品id")
    private Integer id;

    @Schema(title = "商品类型 1:实物 2:虚拟 3:卡密")
    private Integer type;

    @Schema(title = "商品名称")
    private String name;

    @Schema(title = "商品副标题")
    private String subName;

    @Schema(title = "商品分类")
    private Integer cateId;

    @Schema(title = "单位")
    private String unit;

    @Schema(title = "轮播图")
    private String sliderImage;

    @Schema(title = "视频地址")
    private String videoSrc;

    @Schema(title = "销量")
    private Integer sales;

    @Schema(title = "浏览量")
    private Integer views;

    @Schema(title = "收藏数")
    private Integer collects;

    @Schema(title = "规格 1:单规格 2:多规格")
    private Integer spec;

    @Schema(title = "销售价格")
    private BigDecimal price;

    @Schema(title = "成本价格")
    private BigDecimal costPrice;

    @Schema(title = "划线原价")
    private BigDecimal originalPrice;

    @Schema(title = "邮费")
    private BigDecimal postage;

    @Schema(title = "商品编码")
    private String spu;

    @Schema(title = "库存数")
    private Integer stock;

    @Schema(title = "重量 KG")
    private BigDecimal weight;

    @Schema(title = "体积 m³")
    private BigDecimal volume;

    @Schema(title = "关联的用户标签")
    private String userLabel;

    @Schema(title = "是否上架 1:是 2:否 3:违规下架")
    private Integer isShow;

    @Schema(title = "是否热门 1:是 2:否")
    private Integer isHot;

    @Schema(title = "是否推荐 1:是 2:否")
    private Integer isRecommend;

    @Schema(title = "是否新品 1:是 2:否")
    private Integer isNew;

    @Schema(title = "是否删除 1:是 2:否")
    private Integer isDel;

    @Schema(title = "运费模板id")
    private Integer shippingTplId;

    @Schema(title = "运费设置 1:固定 2:运费模板")
    private Integer freight;

    @Schema(title = "seo标题")
    private String seoTitle;

    @Schema(title = "seo关键词")
    private String seoKeywords;

    @Schema(title = "seo描述")
    private String seoDesc;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}