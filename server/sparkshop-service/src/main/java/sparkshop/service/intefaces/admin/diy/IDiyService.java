// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.diy;

import sparkshop.service.vo.admin.diy.DiyArticleVo;
import sparkshop.service.vo.admin.diy.DiyGoodsQueryVo;
import sparkshop.service.vo.admin.diy.DiyGoodsVo;
import sparkshop.service.vo.admin.diy.DiySaveVo;
import sparkshop.service.vo.admin.website.ArticleQueryVo;

import java.util.List;
import java.util.Map;

public interface IDiyService {

    /**
     * 获取diy数据
     * @return Map<String, String>
     */
    Map<String, String> getDiyInfo();

    /**
     * 获取商品列表
     * @param queryVo DiyGoodsQueryVo
     * @return List<DiyGoodsVo>
     */
    List<DiyGoodsVo> getGoodsList(DiyGoodsQueryVo queryVo);

    /**
     * 获取文章列表
     * @param articleQueryVo ArticleQueryVo
     * @return List<DiyArticleVo>
     */
    List<DiyArticleVo> getArticleList(ArticleQueryVo articleQueryVo);

    /**
     * 保存diy配置
     * @param diySaveVo DiySaveVo
     */
    void saveDiy(DiySaveVo diySaveVo);
}
