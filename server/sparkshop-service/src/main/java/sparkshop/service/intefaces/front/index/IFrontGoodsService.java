// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.index;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.front.goods.GoodsByCateItemVo;
import sparkshop.service.vo.front.goods.GoodsByCateQueryVo;
import sparkshop.service.vo.front.goods.GoodsDetailResponseVo;
import sparkshop.service.vo.front.goods.GoodsRuleDetailResponseVo;

public interface IFrontGoodsService {
    
    /**
     * 获取商品详情
     * @param id 商品ID
     * @return GoodsDetailResponseVo
     */
    GoodsDetailResponseVo getGoodsDetail(Integer id);
    
    /**
     * 获取商品规格详情
     * @param goodsId 商品ID
     * @param sku SKU
     * @return GoodsRuleDetailResponseVo
     */
    GoodsRuleDetailResponseVo getGoodsRuleDetail(Integer goodsId, String sku);
    
    /**
     * 根据分类ID获取商品列表
     * @param queryVo 查询参数
     * @return GoodsByCateResponseVo
     */
    PageResult<GoodsByCateItemVo> getGoodsByCate(GoodsByCateQueryVo queryVo);
}
