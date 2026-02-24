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
import sparkshop.service.intefaces.admin.user.IUserLabelService;
import sparkshop.service.validate.admin.user.UserLabelAddValidate;
import sparkshop.service.validate.admin.user.UserLabelEditValidate;
import sparkshop.service.vo.admin.user.UserLabelVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/label")
@Tag(name = "用户标签")
public class UserLabelController {

    @Autowired
    IUserLabelService iUserLabelService;

    @GetMapping("/index")
    @Operation(summary="用户标签列表")
    public AjaxResult<PageResult<UserLabelVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iUserLabelService.getUserLabelList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary="添加标签")
    public AjaxResult<Object> add(@RequestBody @Valid UserLabelAddValidate validate) {

        iUserLabelService.addUserLabel(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary="编辑标签")
    public AjaxResult<Object> edit(@RequestBody @Valid UserLabelEditValidate validate) {

        iUserLabelService.editUserLabel(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary="删除标签")
    public AjaxResult<Object> del(Integer id) {

        iUserLabelService.delUserLabel(id);
        return AjaxResult.success();
    }
}
