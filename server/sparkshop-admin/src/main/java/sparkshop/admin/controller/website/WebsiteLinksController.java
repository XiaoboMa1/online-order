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
import sparkshop.service.intefaces.admin.website.IWebsiteLinksService;
import sparkshop.service.validate.admin.website.WebsiteValidate;
import sparkshop.service.vo.admin.website.WebsiteLinksVo;
import sparkshop.service.vo.common.ComQueryVo;

@RequestMapping("admin/links")
@RestController
@Tag(name = "友情链接管理")
public class WebsiteLinksController {

    @Autowired
    IWebsiteLinksService iWebsiteLinksService;

    @GetMapping("/index")
    @Operation(summary = "友链列表")
    public AjaxResult<PageResult<WebsiteLinksVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iWebsiteLinksService.getWebsiteLinksList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加友链")
    public AjaxResult<Object> add(@RequestBody @Valid WebsiteValidate validate) {

        iWebsiteLinksService.addWebsiteLinks(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑友链")
    public AjaxResult<Object> edit(@RequestBody @Valid WebsiteValidate validate) {

        iWebsiteLinksService.editWebsiteLinks(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除友链")
    public AjaxResult<Object> del(Integer id) {

        iWebsiteLinksService.delWebsiteLinks(id);
        return AjaxResult.success();
    }
}