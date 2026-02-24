// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.user.IUserService;
import sparkshop.service.validate.admin.user.UserBalanceValidate;
import sparkshop.service.validate.admin.user.UserAddValidate;
import sparkshop.service.validate.admin.user.UserEditValidate;
import sparkshop.service.vo.admin.user.UserBaseDataVo;
import sparkshop.service.vo.admin.user.UserQueryVo;
import sparkshop.service.vo.admin.user.UserVo;

@RestController
@RequestMapping("admin/user")
@Tag(name = "用户管理")
public class UserController {

    @Autowired
    IUserService iUserService;

    @GetMapping("/index")
    @Operation(summary="获取用户数据")
    public AjaxResult<PageResult<UserVo>> index(UserQueryVo queryVo) {

        return AjaxResult.success(iUserService.getUserList(queryVo));
    }

    @GetMapping("/base")
    @Operation(summary="用户基础信息")
    public AjaxResult<UserBaseDataVo> userBase() {

        return AjaxResult.success(iUserService.getUserBase());
    }

    @PostMapping("/add")
    @Operation(summary="添加用户")
    public AjaxResult<Object> add(@RequestBody @Valid UserAddValidate validate) {

        iUserService.addUser(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary="编辑用户")
    public AjaxResult<Object> edit(@RequestBody @Valid UserEditValidate validate) {

        iUserService.editUser(validate);
        return AjaxResult.success();
    }

    @PostMapping("/balance")
    @Operation(summary="修改用户余额")
    public AjaxResult<Object> balance(@RequestBody @Valid UserBalanceValidate validate) {

        iUserService.changeBalance(validate);
        return AjaxResult.success();
    }
}
