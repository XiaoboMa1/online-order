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
import sparkshop.service.entity.goods.GoodsRule;
import sparkshop.service.entity.goods.GoodsRuleExtend;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "商品规格查询")
public class GoodsRuleReturnVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品规格扩展")
    private List<GoodsRuleExtend> extend;

    @Schema(title = "商品库存信息")
    private GoodsInfo goodsInfo;

    @Schema(title = "商品规格信息")
    private GoodsRule ruleData;

    @Data
    @Schema(title = "商品规格查询")
    public static class GoodsInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品库存")
        private Integer stock;
    }
}