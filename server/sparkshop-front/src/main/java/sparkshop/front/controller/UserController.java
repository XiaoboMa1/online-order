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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.user.IFrontUserService;
import sparkshop.service.intefaces.front.login.ILoginService;
import sparkshop.service.vo.front.user.UserBaseInfoResponseVo;
import sparkshop.service.vo.front.user.UserInfoResponseVo;
import sparkshop.service.vo.front.user.UserUpdateInfoRequestVo;
import sparkshop.service.vo.front.user.UserChangePhoneRequestVo;
import sparkshop.service.vo.front.user.UserChangePasswordRequestVo;
import sparkshop.service.validate.front.login.BindPhoneNumberValidate;

@RestController
@RequestMapping("api/user")
@Tag(name = "用户接口")
public class UserController {

    @Autowired
    private IFrontUserService userService;

    @Autowired
    private ILoginService loginService;

    @GetMapping("/index")
    @Operation(summary = "用户基础信息")
    public AjaxResult<UserBaseInfoResponseVo> index() {

        return AjaxResult.success(userService.getUserBaseInfo());
    }

    @GetMapping("/info")
    @Operation(summary = "用户设置信息")
    public AjaxResult<UserInfoResponseVo> info() {

        return AjaxResult.success(userService.getUserInfo());
    }

    @PostMapping("/update")
    @Operation(summary = "更新用户信息")
    public AjaxResult<Object> updateInfo(@Valid @RequestBody UserUpdateInfoRequestVo request) {

        userService.updateInfo(request);
        return AjaxResult.success();
    }

    @PostMapping("/changePhone")
    @Operation(summary = "修改手机号")
    public AjaxResult<Object> changePhone(@Valid @RequestBody UserChangePhoneRequestVo request) {

        userService.changePhone(request);
        return AjaxResult.success();
    }

    @PostMapping("/changePassword")
    @Operation(summary = "修改密码")
    public AjaxResult<Object> changePassword(@Valid @RequestBody UserChangePasswordRequestVo request) {

        userService.changePassword(request);
        return AjaxResult.success();
    }

    @PostMapping("/bindPhoneNumber")
    @Operation(summary = "绑定手机号")
    public AjaxResult<Object> bindPhoneNumber(@RequestBody BindPhoneNumberValidate validate) {

        loginService.bindPhoneNumber(validate);
        return AjaxResult.success();
    }
}
