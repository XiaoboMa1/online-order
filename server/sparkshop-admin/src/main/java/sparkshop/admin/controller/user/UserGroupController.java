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
import sparkshop.service.intefaces.admin.user.IUserGroupService;
import sparkshop.service.validate.admin.user.UserGroupAddValidate;
import sparkshop.service.validate.admin.user.UserGroupEditValidate;
import sparkshop.service.vo.admin.user.UserGroupVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/userGroup")
@Tag(name = "用户分组管理")
public class UserGroupController {

    @Autowired
    IUserGroupService iUserGroupService;

    @GetMapping("/index")
    @Operation(summary="分组列表")
    public AjaxResult<PageResult<UserGroupVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iUserGroupService.getUserGroupList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary="添加分组")
    public AjaxResult<Object> add(@RequestBody @Valid UserGroupAddValidate validate) {

        iUserGroupService.addUserGroup(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary="编辑分组")
    public AjaxResult<Object> edit(@RequestBody @Valid UserGroupEditValidate validate) {

        iUserGroupService.editUserGroup(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary="删除分组")
    public AjaxResult<Object> del(Integer id) {

        iUserGroupService.delUserGroup(id);
        return AjaxResult.success();
    }
}
