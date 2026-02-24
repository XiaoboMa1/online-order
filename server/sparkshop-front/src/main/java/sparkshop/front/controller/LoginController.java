// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.login.ILoginService;
import sparkshop.service.validate.front.login.LoginByAccountValidate;
import sparkshop.service.validate.front.login.LoginBySmsValidate;
import sparkshop.service.validate.front.login.LoginByWechatValidate;
import sparkshop.service.validate.front.login.UserRegValidate;
import sparkshop.service.vo.front.login.FrontLoginReturnVo;

@RestController
@RequestMapping("api/login")
@Tag(name = "登录接口")
public class LoginController {

    @Autowired
    private ILoginService loginService;

    @PostMapping("/loginByAccount")
    @Operation(summary = "账号密码登录")
    public AjaxResult<FrontLoginReturnVo> loginByAccount(@RequestBody LoginByAccountValidate validate) {

        return AjaxResult.success(loginService.loginByAccount(validate));
    }

    @PostMapping("/loginBySms")
    @Operation(summary = "短信验证码登录")
    public AjaxResult<FrontLoginReturnVo> loginBySms(@RequestBody LoginBySmsValidate validate) {

        return AjaxResult.success(loginService.loginBySms(validate));
    }

    @PostMapping("/loginByWechat")
    @Operation(summary = "微信授权登录")
    public AjaxResult<FrontLoginReturnVo> loginByWechat(@RequestBody LoginByWechatValidate validate) {

        return AjaxResult.success(loginService.loginByWechat(validate));
    }

    @PostMapping("/reg")
    @Operation(summary = "用户注册")
    public AjaxResult<FrontLoginReturnVo> reg(@RequestBody UserRegValidate validate) {

        return AjaxResult.success(loginService.userReg(validate));
    }
}
