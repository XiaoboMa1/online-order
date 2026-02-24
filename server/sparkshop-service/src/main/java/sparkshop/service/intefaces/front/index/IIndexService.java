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

import sparkshop.service.entity.website.WebsiteSlider;
import sparkshop.service.vo.front.index.*;

import java.util.List;

public interface IIndexService {

    /**
     * 获取首页数据
     * @return IndexDataVo
     */
    IndexDataVo getIndexData();

    /**
     * 获取首页幻灯
     * @param position Integer
     * @return List<WebsiteSlider>
     */
    List<WebsiteSlider> getSlider(Integer position);

    /**
     * 获取首页商品列表
     * @param queryVo GoodsListQueryVo
     * @return List<GoodsListVo>
     */
    List<GoodsListVo> getGoodsList(GoodsListQueryVo queryVo);

    /**
     * 获取首页优惠券列表
     * @return List<CouponListVo>
     */
    List<CouponListVo> getCouponList();

    /**
     * 获取文章列表
     * @param cateId Integer 分类ID
     * @param num Integer 数量
     * @return List<ArticleListVo>
     */
    List<ArticleListVo> getArticleList(Integer cateId, Integer num);

    /**
     * 获取秒杀首页数据
     * @return SeckillHomeDataVo
     */
    SeckillHomeDataVo getSeckillHomeData();

    /**
     * 获取商城配置
     * @return IndexConfVo
     */
    IndexConfVo getMarketingConfig(Integer goodsId);

    /**
     * 搜索商品
     * @param queryVo SearchQueryVo
     * @return SearchResultVo
     */
    SearchResultVo searchGoods(SearchQueryVo queryVo);
}
