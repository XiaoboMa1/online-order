// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.goods;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.goods.GoodsRuleTplValidate;
import sparkshop.service.vo.admin.goods.GoodsRuleQueryVo;
import sparkshop.service.vo.admin.goods.GoodsRuleReturnVo;
import sparkshop.service.vo.admin.goods.GoodsRuleTplVo;

/**
 * 商品规格
 */
public interface IGoodsRuleService {

    /**
     * 商品规格模板
     * @param queryVo GoodsRuleQueryVo
     * @return PageResult<GoodsRuleTplVo>
     */
    PageResult<GoodsRuleTplVo> getRuleList(GoodsRuleQueryVo queryVo);

    /**
     * 新增商品规格
     * @param validate GoodsRuleTplValidate
     */
    void addGoodRule(GoodsRuleTplValidate validate);

    /**
     * 编辑商品规格
     * @param validate GoodsRuleTplValidate
     */
    void editGoodRule(GoodsRuleTplValidate validate);

    /**
     * 删除商品规格
     * @param id Integer
     */
    void delGoodRule(Integer id);

    /**
     * 根据商品id获取规格
     * @param goodsId Integer
     * @return GoodsRuleReturnVo
     */
    GoodsRuleReturnVo getRuleByGoodsId(Integer goodsId);
}
