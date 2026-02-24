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
import sparkshop.service.intefaces.admin.system.ISetCityService;
import sparkshop.service.validate.admin.system.SetCityValidate;
import sparkshop.service.vo.admin.system.SetCityVo;

import java.util.List;

@RequestMapping("admin/city")
@RestController
@Tag(name = "地区数据管理")
public class SetCityController {

    @Autowired
    ISetCityService iSetCityService;

    @GetMapping("/index")
    @Operation(summary = "城市列表")
    public AjaxResult<List<SetCityVo>> index() {

        return AjaxResult.success(iSetCityService.getAllCity());
    }

    @PostMapping("/add")
    @Operation(summary = "添加城市")
    public AjaxResult<Object> add(@RequestBody @Valid SetCityValidate validate) {

        iSetCityService.addCity(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑城市")
    public AjaxResult<Object> edit(@RequestBody @Valid SetCityValidate validate) {

        iSetCityService.editCity(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除城市")
    public AjaxResult<Object> del(Integer id) {

        iSetCityService.delCity(id);
        return AjaxResult.success();
    }

    @GetMapping("/area")
    @Operation(summary = "所有区域")
    public AjaxResult<List<SetCityVo>> area(Integer level) {

        return AjaxResult.success(iSetCityService.getArea(level));
    }
}