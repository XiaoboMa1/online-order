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
import sparkshop.service.intefaces.admin.user.IUserLevelService;
import sparkshop.service.validate.admin.user.UserLevelAddValidate;
import sparkshop.service.validate.admin.user.UserLevelEditValidate;
import sparkshop.service.vo.admin.user.UserLevelVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/userLevel")
@Tag(name = "用户等级管理")
public class UserLevelController {

    @Autowired
    IUserLevelService iUserLevelService;

    @GetMapping("/index")
    @Operation(summary="用户等级列表")
    public AjaxResult<PageResult<UserLevelVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iUserLevelService.getUserLevelList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary="添加等级")
    public AjaxResult<Object> add(@RequestBody @Valid UserLevelAddValidate validate) {

        iUserLevelService.addUserLevel(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary="编辑等级")
    public AjaxResult<Object> edit(@RequestBody @Valid UserLevelEditValidate validate) {

        iUserLevelService.editUserLevel(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary="删除等级")
    public AjaxResult<Object> del(Integer id) {

        iUserLevelService.delUserLevel(id);
        return AjaxResult.success();
    }
}
