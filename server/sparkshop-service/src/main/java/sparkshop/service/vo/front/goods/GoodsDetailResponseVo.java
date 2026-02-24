// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "商品详情响应Vo")
public class GoodsDetailResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品详情")
    private GoodsDetailVo goodsDetail;

    @Schema(title = "商品属性")
    private List<GoodsAttrVo> goodsAttr;

    @Schema(title = "商品内容")
    private GoodsContentVo goodsContent;

    @Schema(title = "商品规格")
    private GoodsRuleVo goodsRule;

    @Schema(title = "商品规格具体数据")
    private List<GoodsRuleExtendVo> goodsRuleMap;

    @Schema(title = "评论总数")
    private Integer commentTotal;

    @Schema(title = "好评百分比")
    private Integer goodPercent;

    @Schema(title = "是否收藏")
    private Boolean favorite;
}