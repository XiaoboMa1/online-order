// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.login;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.validate.admin.login.LoginValidate;
import sparkshop.service.intefaces.admin.login.ILoginService;
import sparkshop.service.vo.admin.login.CaptchaVo;
import sparkshop.service.vo.admin.login.LoginReturnVo;

@RequestMapping("admin/login")
@RestController
@Tag(name = "登录接口")
public class LoginController {

    @Autowired
    ILoginService iLoginService;

    @PostMapping("/doLogin")
    @Operation(summary = "执行登录接口")
    public AjaxResult<LoginReturnVo> doLogin(@RequestBody @Valid LoginValidate validate) {

        return AjaxResult.success(iLoginService.doLogin(validate));
    }

    @GetMapping("/captcha")
    @Operation(summary = "登录验证码接口")
    public AjaxResult<CaptchaVo> captcha() {

        return AjaxResult.success(iLoginService.getCaptcha());
    }
}
