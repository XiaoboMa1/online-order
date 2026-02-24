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
import sparkshop.service.validate.admin.goods.GoodsAttrTplValidate;
import sparkshop.service.vo.admin.goods.GoodsAttrTplVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IGoodsAttrTplService {

    /**
     * 商户参数模板列表
     * @param queryVo ComQueryVo
     * @return PageResult<GoodsAttrTplVo>
     */
    PageResult<GoodsAttrTplVo> getGoodsAttrTplList(ComQueryVo queryVo);

    /**
     * 添加商品参数
     * @param validate GoodsAttrTplValidate
     */
    void addGoodsAttrTpl(GoodsAttrTplValidate validate);

    /**
     * 编辑商品参数 GoodsAttrTplValidate
     * @param validate GoodsAttrTplValidate
     */
    void editGoodsAttrTpl(GoodsAttrTplValidate validate);

    /**
     * 删除商品参数
     * @param id Integer
     */
    void delGoodsAttrTpl(Integer id);
}
