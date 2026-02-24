// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.user;

import sparkshop.service.validate.admin.user.UserAgreementValidate;

import java.util.Map;

public interface IUserAgreementService {

    /**
     * 获取全部的协议
     * @return List<Map<Integer, String>>
     */
    Map<Integer, String> getAgreementList();

    /**
     * 编辑协议
     * @param validate UserAgreementValidate
     */
    void editAgreement(UserAgreementValidate validate);
}
