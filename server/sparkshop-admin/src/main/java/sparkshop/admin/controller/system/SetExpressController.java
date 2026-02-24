// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.system;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.system.ISetExpressService;
import sparkshop.service.validate.admin.website.SetExpressValidate;
import sparkshop.service.vo.admin.system.SetExpressVo;
import sparkshop.service.vo.common.ComQueryVo;

@RequestMapping("admin/express")
@RestController
@Tag(name = "物流公司管理")
public class SetExpressController {

    @Autowired
    ISetExpressService iSetExpressService;

    @GetMapping("/index")
    @Operation(summary = "物流公司列表")
    public AjaxResult<PageResult<SetExpressVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iSetExpressService.getExpressList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "物流公司列表")
    public AjaxResult<Object> add(@RequestBody @Valid SetExpressValidate validate) {

        iSetExpressService.addExpress(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "物流公司列表")
    public AjaxResult<Object> edit(@RequestBody @Valid SetExpressValidate validate) {

        iSetExpressService.editExpress(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除物流公司")
    public AjaxResult<Object> del(Integer id) {

        iSetExpressService.deleteExpress(id);
        return AjaxResult.success();
    }
}
