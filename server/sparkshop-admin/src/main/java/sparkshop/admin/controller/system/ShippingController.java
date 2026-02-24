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
import sparkshop.service.intefaces.admin.website.IShippingTemplatesService;
import sparkshop.service.validate.admin.system.ShippingTemplatesValidate;
import sparkshop.service.vo.admin.system.ShippingInfoVo;
import sparkshop.service.vo.admin.system.ShippingTemplatesVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("merchant/shipping")
@Tag(name = "运费模板管理")
public class ShippingController {

    @Autowired
    IShippingTemplatesService iShippingTemplatesService;

    @GetMapping("/index")
    @Operation(summary = "运费模板列表")
    public AjaxResult<PageResult<ShippingTemplatesVo>> index(ComQueryVo queryVo) {

        PageResult<ShippingTemplatesVo> pageRes = iShippingTemplatesService.getShippingTplList(queryVo);
        return AjaxResult.success(pageRes);
    }

    @PostMapping("/add")
    @Operation(summary = "添加运费模板")
    public AjaxResult<Object> add(@RequestBody @Valid ShippingTemplatesValidate validate) {

        iShippingTemplatesService.addShippingTpl(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑运费模板")
    public AjaxResult<Object> edit(@RequestBody @Valid ShippingTemplatesValidate validate) {

        iShippingTemplatesService.editShippingTpl(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除运费模板")
    public AjaxResult<Object> del(Integer id) {

        iShippingTemplatesService.delShippingTpl(id);
        return AjaxResult.success();
    }

    @GetMapping("/edit")
    @Operation(summary = "获取编辑信息")
    public AjaxResult<ShippingInfoVo> info(Integer id) {

        return AjaxResult.success(iShippingTemplatesService.getShippingInfo(id));
    }
}
