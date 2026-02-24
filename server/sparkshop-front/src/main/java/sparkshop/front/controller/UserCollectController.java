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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.front.user.IUserCollectService;
import sparkshop.service.validate.front.user.UserCollectAddValidate;
import sparkshop.service.vo.common.ComPageVo;
import sparkshop.service.vo.front.user.UserCollectVo;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/userCollect")
@Tag(name = "用户收藏接口")
public class UserCollectController {

    @Autowired
    private IUserCollectService userCollectService;

    @GetMapping("/myCollect")
    @Operation(summary = "获取我的收藏列表")
    public AjaxResult<PageResult<UserCollectVo>> list(ComPageVo pageVo) {

        return AjaxResult.success(userCollectService.getCollectList(pageVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加收藏")
    public AjaxResult<Object> add(@RequestBody @Valid UserCollectAddValidate validate) {

        userCollectService.addCollect(validate);
        return AjaxResult.success();
    }

    @GetMapping("/remove")
    @Operation(summary = "根据ID移除收藏")
    public AjaxResult<Object> removeById(@Parameter(description = "收藏id", required = true) @RequestParam Integer id) {

        userCollectService.removeById(id);
        return AjaxResult.success();
    }
}
