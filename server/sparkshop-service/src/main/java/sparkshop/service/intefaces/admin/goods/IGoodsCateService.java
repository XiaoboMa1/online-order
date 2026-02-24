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

import sparkshop.service.validate.admin.goods.GoodsCateAddValidate;
import sparkshop.service.validate.admin.goods.GoodsCateEditValidate;
import sparkshop.service.vo.admin.goods.GoodsCateInfoVo;
import sparkshop.service.vo.admin.goods.GoodsCateVo;

import java.util.List;

/**
 * 商品分类
 */
public interface IGoodsCateService {

    /**
     * 商品分类列表
     * @return List<GoodsCateVo>
     */
    List<GoodsCateVo> getCateList();

    /**
     * 添加分类
     * @param goodsCateAddValidate GoodsCateAddValidate
     */
    void addCate(GoodsCateAddValidate goodsCateAddValidate);

    /**
     * 编辑分类
     * @param goodsCateAddValidate GoodsCateEditValidate
     */
    void editCate(GoodsCateEditValidate goodsCateAddValidate);

    /**
     * 获取分类详情
     * @param id Integer
     * @return GoodsCateInfoVo
     */
    GoodsCateInfoVo getCateInfo(Integer id);

    /**
     * 删除分类
     * @param id Integer
     */
    void delCate(Integer id);
}
