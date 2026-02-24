// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.system;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.website.SetExpressValidate;
import sparkshop.service.vo.admin.system.SetExpressVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface ISetExpressService {

    /**
     * 获取物流公司名称
     * @param queryVo ComQueryVo
     * @return PageResult<SetExpressVo>
     */
    PageResult<SetExpressVo> getExpressList(ComQueryVo queryVo);

    /**
     * 新增物流公司
     * @param validate SetExpressValidate
     */
    void addExpress(SetExpressValidate validate);

    /**
     * 编辑物流公司
     * @param validate SetExpressValidate
     */
    void editExpress(SetExpressValidate validate);

    /**
     * 删除物流公司
     * @param id Integer
     */
    void deleteExpress(Integer id);
}
