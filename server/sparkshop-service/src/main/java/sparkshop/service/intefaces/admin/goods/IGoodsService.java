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
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.goods.GoodsShelfValidate;
import sparkshop.service.vo.admin.goods.GoodsAddVo;
import sparkshop.service.vo.admin.goods.GoodsEditVo;
import sparkshop.service.vo.admin.goods.GoodsQueryVo;
import sparkshop.service.vo.admin.goods.GoodsVo;

public interface IGoodsService {

    /**
     * 获取商品列表
     * @param queryVo GoodsQueryVo
     * @return PageResult<GoodsVo>
     */
    PageResult<GoodsVo> getGoodsList(GoodsQueryVo queryVo);

    /**
     * 获取商品添加基础信息
     * @return GoodsAddVo
     */
    GoodsAddVo getGoodsAddInfo();

    /**
     * 添加商品
     * @param validate GoodsAddValidate
     */
    void addGoods(GoodsAddValidate validate);

    /**
     * 编辑商品
     * @param validate GoodsAddValidate
     */
    void editGoods(GoodsAddValidate validate);

    /**
     * 获取商品编辑基础信息
     * @return GoodsAddVo
     */
    GoodsEditVo getGoodsEditInfo(Integer id);

    /**
     * 上下架商品
     * @param validate GoodsShelfValidate
     */
    void shelfGoods(GoodsShelfValidate validate);

    /**
     * 删除商品
     * @param id Integer
     */
    void delGoods(Integer id);

    /**
     * 恢复商品
     * @param id Integer
     */
    void removeGoods(Integer id);
}
