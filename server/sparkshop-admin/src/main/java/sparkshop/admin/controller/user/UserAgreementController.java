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
import sparkshop.service.intefaces.admin.user.IUserAgreementService;
import sparkshop.service.validate.admin.user.UserAgreementValidate;

import java.util.Map;

@RestController
@RequestMapping("admin/system")
@Tag(name = "用户协议管理")
public class UserAgreementController {

    @Autowired
    IUserAgreementService iUserAgreementService;

    @GetMapping("/agreement")
    @Operation(summary="用户协议信息")
    public AjaxResult<Map<Integer, String>> index() {

        return AjaxResult.success(iUserAgreementService.getAgreementList());
    }

    @PostMapping("/agreement")
    @Operation(summary="用户协议信息")
    public AjaxResult<Object> save(@RequestBody @Valid UserAgreementValidate validate) {

        iUserAgreementService.editAgreement(validate);
        return AjaxResult.success();
    }
}