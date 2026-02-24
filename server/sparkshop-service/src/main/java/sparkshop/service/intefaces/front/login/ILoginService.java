// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.login;

import sparkshop.service.validate.front.login.BindPhoneNumberValidate;
import sparkshop.service.validate.front.login.LoginByAccountValidate;
import sparkshop.service.validate.front.login.LoginBySmsValidate;
import sparkshop.service.validate.front.login.LoginByWechatValidate;
import sparkshop.service.validate.front.login.UserRegValidate;
import sparkshop.service.vo.front.login.FrontLoginReturnVo;

public interface ILoginService {

    /**
     * 账号密码登录
     * @param validate LoginByAccountValidate
     * @return FrontLoginReturnVo
     */
    FrontLoginReturnVo loginByAccount(LoginByAccountValidate validate);

    /**
     * 验证码登录
     * @param validate LoginBySmsValidate
     * @return FrontLoginReturnVo
     */
    FrontLoginReturnVo loginBySms(LoginBySmsValidate validate);

    /**
     * 微信授权登录
     * @param validate LoginByWechatValidate
     * @return FrontLoginReturnVo
     */
    FrontLoginReturnVo loginByWechat(LoginByWechatValidate validate);

    /**
     * 绑定手机号
     * @param validate BindPhoneNumberValidate
     */
    void bindPhoneNumber(BindPhoneNumberValidate validate);

    /**
     * 用户注册
     * @param validate UserRegValidate
     * @return FrontLoginReturnVo
     */
    FrontLoginReturnVo userReg(UserRegValidate validate);
}