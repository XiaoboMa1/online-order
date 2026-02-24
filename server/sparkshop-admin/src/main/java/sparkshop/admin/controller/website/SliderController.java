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
import sparkshop.service.intefaces.admin.website.IWebsiteSliderService;
import sparkshop.service.validate.admin.website.WebSliderValidate;
import sparkshop.service.vo.admin.website.WebsiteSliderVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/slider")
@Tag(name = "幻灯管理")
public class SliderController {

    @Autowired
    IWebsiteSliderService iWebsiteSliderService;

    @GetMapping("/index")
    @Operation(summary = "幻灯列表")
    public AjaxResult<PageResult<WebsiteSliderVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iWebsiteSliderService.getSliderList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加幻灯")
    public AjaxResult<Object> add(@RequestBody @Valid WebSliderValidate validate) {

        iWebsiteSliderService.addWebsiteSlider(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑幻灯")
    public AjaxResult<Object> edit(@RequestBody @Valid WebSliderValidate validate) {

        iWebsiteSliderService.editWebsiteSlider(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除幻灯")
    public AjaxResult<Object> del(Integer id) {

        iWebsiteSliderService.delWebsiteSlider(id);
        return AjaxResult.success();
    }
}
