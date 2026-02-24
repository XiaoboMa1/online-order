// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.goods;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.goods.IGoodsAttrTplService;
import sparkshop.service.validate.admin.goods.GoodsAttrTplValidate;
import sparkshop.service.vo.admin.goods.GoodsAttrTplVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/goodsAttr")
@Tag(name = "商品参数管理")
public class GoodsAttrController {

    @Autowired
    IGoodsAttrTplService iGoodsAttrTplService;

    @GetMapping("/index")
    @Operation(summary="商品参数列表")
    public AjaxResult<PageResult<GoodsAttrTplVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iGoodsAttrTplService.getGoodsAttrTplList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary="添加商品参数")
    public AjaxResult<Object> add(@RequestBody @Valid GoodsAttrTplValidate validate) {

        iGoodsAttrTplService.addGoodsAttrTpl(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary="编辑商品参数")
    public AjaxResult<Object> edit(@RequestBody @Valid GoodsAttrTplValidate validate) {

        iGoodsAttrTplService.editGoodsAttrTpl(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary="删除商品参数")
    public AjaxResult<Object> del(Integer id) {

        iGoodsAttrTplService.delGoodsAttrTpl(id);
        return AjaxResult.success();
    }
}
