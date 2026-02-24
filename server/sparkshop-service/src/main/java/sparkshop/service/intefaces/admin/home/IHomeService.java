// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.home;

import sparkshop.service.validate.admin.login.PasswordValidate;
import sparkshop.service.vo.admin.home.HomeDataVo;

/**
 * 首页数据接口
 */
public interface IHomeService {

    /**
     * 首页统计数据
     * @return HomeDataVo
     */
    HomeDataVo getHomeData();

    /**
     * 编辑密码
     * @param validate PasswordValidate
     */
    void changePassword(PasswordValidate validate);
}
