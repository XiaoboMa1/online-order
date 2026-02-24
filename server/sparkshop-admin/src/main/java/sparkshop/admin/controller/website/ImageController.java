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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.website.IComImagesService;
import sparkshop.service.validate.admin.website.UploadValidate;
import sparkshop.service.vo.admin.website.ComImagesVo;
import sparkshop.service.vo.admin.website.ImageSearchVo;

@RestController
@RequestMapping("admin/comImages")
@Tag(name = "图片管理")
public class ImageController {

    @Autowired
    IComImagesService comImagesService;

    @GetMapping("/index")
    @Operation(summary = "分类下的图片")
    public AjaxResult<PageResult<ComImagesVo>> index(ImageSearchVo searchVo) {

        return AjaxResult.success(comImagesService.getImageList(searchVo));
    }

    @PostMapping("/upload")
    @Operation(summary = "上传图片")
    public AjaxResult<Object> upload(UploadValidate validate) {

        comImagesService.uploadFile(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除图片")
    public AjaxResult<Object> del(String ids) {

        comImagesService.deleteImages(ids);
        return AjaxResult.success();
    }
}
