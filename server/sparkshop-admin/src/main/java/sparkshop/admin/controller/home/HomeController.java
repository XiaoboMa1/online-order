// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.home;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.admin.home.IHomeService;
import sparkshop.service.validate.admin.login.PasswordValidate;
import sparkshop.service.vo.admin.home.HomeDataVo;

@RequestMapping("admin/index")
@RestController
@Tag(name = "首页接口")
public class HomeController {

    @Autowired
    IHomeService iHomeService;

    @GetMapping("/home")
    @Operation(summary = "首页统计")
    public AjaxResult<HomeDataVo> index() {

        return AjaxResult.success(iHomeService.getHomeData());
    }

    @PostMapping("/password")
    @Operation(summary = "编辑密码")
    public AjaxResult<Object> password(@RequestBody @Valid PasswordValidate validate) {

        iHomeService.changePassword(validate);
        return AjaxResult.success();
    }
}