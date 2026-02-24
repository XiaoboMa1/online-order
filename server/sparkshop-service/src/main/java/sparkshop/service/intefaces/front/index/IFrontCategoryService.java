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

import sparkshop.service.vo.front.category.GoodsCategoryVo;

import java.util.List;

/**
 * 前端商品分类服务接口
 */
public interface IFrontCategoryService {
    
    /**
     * 获取商品分类列表
     * @return List<GoodsCategoryVo>
     */
    List<GoodsCategoryVo> getCategoryList();
}