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
import lombok.EqualsAndHashCode;
import sparkshop.service.entity.goods.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(title = "商品编辑基础信息vo")
public class GoodsEditVo extends GoodsAddVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品信息")
    private Goods info;

    @Schema(title = "商品规格")
    private GoodsRule ruleData;

    @Schema(title = "商品规格扩展")
    private List<GoodsRuleExtend> extend;

    @Schema(title = "商品详情")
    private GoodsContent content;

    @Schema(title = "商品参数")
    private List<GoodsAttr> attrData;
}
