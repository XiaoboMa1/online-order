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
import sparkshop.service.intefaces.admin.website.IAdminUserService;
import sparkshop.service.validate.admin.website.AdminUserValidate;
import sparkshop.service.vo.admin.website.AdminUserVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/admin")
@Tag(name = "管理员管理")
public class AdminUserController {

    @Autowired
    IAdminUserService iAdminUserService;

    @GetMapping("/index")
    @Operation(summary = "管理员列表")
    public AjaxResult<PageResult<AdminUserVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iAdminUserService.getAdminUserList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加管理员")
    public AjaxResult<Object> add(@RequestBody @Valid AdminUserValidate validate) {

        iAdminUserService.addAdminUser(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑管理员")
    public AjaxResult<Object> edit(@RequestBody @Valid AdminUserValidate validate) {

        iAdminUserService.editAdminUser(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除管理员")
    public AjaxResult<Object> del(Integer id) {

        iAdminUserService.delAdminUser(id);
        return AjaxResult.success();
    }
}