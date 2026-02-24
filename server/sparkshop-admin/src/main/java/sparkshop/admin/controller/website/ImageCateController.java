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
import sparkshop.service.intefaces.admin.website.IComImagesCateService;
import sparkshop.service.validate.admin.website.ImageCateValidate;
import sparkshop.service.vo.admin.website.ComImagesCateVo;

import java.util.List;

@RestController
@RequestMapping("admin/comImageCate")
@Tag(name = "图片分类")
public class ImageCateController {

    @Autowired
    IComImagesCateService comImagesCateService;

    @GetMapping("/index")
    @Operation(summary = "图片分类列表")
    public AjaxResult<List<ComImagesCateVo>> index() {

        return AjaxResult.success(comImagesCateService.getAllImagesCate());
    }

    @PostMapping("/add")
    @Operation(summary = "添加图片分类")
    public AjaxResult<Object> add(@RequestBody @Valid ImageCateValidate validate) {

        comImagesCateService.addImageCate(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑图片分类")
    public AjaxResult<Object> edit(@RequestBody @Valid ImageCateValidate validate) {

        comImagesCateService.editImageCate(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除图片分类")
    public AjaxResult<Object> del(Integer id) {

        comImagesCateService.delImageCate(id);
        return AjaxResult.success();
    }
}
