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
import sparkshop.service.intefaces.admin.website.IAdminNodeService;
import sparkshop.service.validate.admin.website.AdminNodeValidate;
import sparkshop.service.vo.admin.system.SystemMenuVo;

import java.util.List;

@RestController
@RequestMapping("admin/menu")
@Tag(name = "菜单管理")
public class AdminNodeController {

    @Autowired
    IAdminNodeService iAdminNodeService;

    @GetMapping("/index")
    @Operation(summary = "菜单列表")
    public AjaxResult<List<SystemMenuVo>> index() {

        return AjaxResult.success(iAdminNodeService.getAdminNodeList());
    }

    @PostMapping("/add")
    @Operation(summary = "添加菜单")
    public AjaxResult<Object> add(@RequestBody @Valid AdminNodeValidate validate) {

        iAdminNodeService.addAdminNode(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑菜单")
    public AjaxResult<Object> edit(@RequestBody @Valid AdminNodeValidate validate) {

        iAdminNodeService.editAdminNode(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除菜单")
    public AjaxResult<Object> del(Integer id) {

        iAdminNodeService.delAdminNode(id);
        return AjaxResult.success();
    }
}
