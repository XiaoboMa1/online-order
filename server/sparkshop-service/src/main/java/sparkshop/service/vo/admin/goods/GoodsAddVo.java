// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.vo.admin.user.UserLabelDataVo;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "商品添加基础信息vo")
public class GoodsAddVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品参数")
    private List<GoodsAttrTplSimpleVo> attr;

    @Schema(title = "分类信息")
    private List<GoodsCateSimpleVo> cate;

    @Schema(title = "标签数据")
    private List<UserLabelDataVo> label;

    @Schema(title = "商品规格")
    private List<GoodsRuleSimpleVo> rule;

    @Schema(title = "运费模板信息")
    private List<ShippingSimpleVo> tpl;

    @Data
    @Schema(title = "商品参数模板vo")
    public static class GoodsAttrTplSimpleVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "参数id")
        private int id;

        @Schema(title = "参数名")
        private String name;

        @Schema(title = "参数值")
        private GoodsAttrSimpleValueVo value;
    }

    @Data
    @Schema(title = "规格参数值vo")
    public static class GoodsAttrSimpleValueVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "参数id")
        private Integer id;

        @Schema(title = "参数项目")
        private List<String> item;

        @Schema(title = "参数值")
        private List<String> value;
    }

    @Data
    @Schema(title = "规格vo")
    public static class GoodsRuleSimpleVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格id")
        private int id;

        @Schema(title = "规格名")
        private String name;

        @Schema(title = "规格值")
        private List<GoodsRuleSimpleValueVo> value;
    }

    @Data
    @Schema(title = "规格值vo")
    public static class GoodsRuleSimpleValueVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格名")
        private String title;

        @Schema(title = "规格值")
        private List<String> item;
    }

    @Data
    @Schema(title = "运费模板简易vo")
    public static class ShippingSimpleVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "运费id")
        private Integer id;

        @Schema(title = "运费名")
        private String name;
    }
}
