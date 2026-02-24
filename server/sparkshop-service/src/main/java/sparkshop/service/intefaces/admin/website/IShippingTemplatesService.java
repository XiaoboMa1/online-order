// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.website;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.system.ShippingTemplatesValidate;
import sparkshop.service.vo.admin.system.ShippingInfoVo;
import sparkshop.service.vo.admin.system.ShippingTemplatesVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IShippingTemplatesService {

    /**
     * 获取运费模板列表
     * @param queryVo ComQueryVo
     * @return PageResult<ShippingTemplates>
     */
    PageResult<ShippingTemplatesVo> getShippingTplList(ComQueryVo queryVo);

    /**
     * 添加模板
     * @param validate ShippingTemplatesValidate
     */
    void addShippingTpl(ShippingTemplatesValidate validate);

    /**
     * 编辑模板
     * @param validate ShippingTemplatesValidate
     */
    void editShippingTpl(ShippingTemplatesValidate validate);

    /**
     * 删除模板
     * @param id Integer
     */
    void delShippingTpl(Integer id);

    /**
     * 编辑运费信息
     * @param id Integer
     * @return ShippingInfoVo
     */
    ShippingInfoVo getShippingInfo(Integer id);
}
