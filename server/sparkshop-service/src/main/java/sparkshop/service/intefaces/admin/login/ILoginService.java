// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.login;

import sparkshop.service.validate.admin.login.LoginValidate;
import sparkshop.service.vo.admin.login.CaptchaVo;
import sparkshop.service.vo.admin.login.LoginReturnVo;

public interface ILoginService {

    /**
     * 处理后台登录
     * @param validate LoginValidate
     * @return LoginReturnVo
     */
    LoginReturnVo doLogin(LoginValidate validate);

    /**
     * 获取图形验证码
     * @return CaptchaVo
     */
    CaptchaVo getCaptcha();
}
