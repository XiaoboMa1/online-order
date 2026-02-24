// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.website;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.website.IAdminRoleService;
import sparkshop.service.validate.admin.website.AdminRoleValidate;
import sparkshop.service.vo.admin.website.AdminRoleVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/role")
@Tag(name = "管理员角色管理")
public class AdminRoleController {

    @Autowired
    IAdminRoleService iAdminRoleService;

    @GetMapping("/index")
    @Operation(summary = "管理员角色列表")
    public AjaxResult<PageResult<AdminRoleVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iAdminRoleService.getAdminRoleList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加管理员角色")
    public AjaxResult<Object> add(@RequestBody @Valid AdminRoleValidate validate) {

        iAdminRoleService.addAdminRole(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑管理员角色")
    public AjaxResult<Object> edit(@RequestBody @Valid AdminRoleValidate validate) {

        iAdminRoleService.editAdminRole(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除管理员角色")
    public AjaxResult<Object> del(Integer id) {

        iAdminRoleService.delAdminRole(id);
        return AjaxResult.success();
    }
}