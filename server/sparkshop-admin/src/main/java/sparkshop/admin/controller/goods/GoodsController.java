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
import sparkshop.service.intefaces.admin.goods.IGoodsService;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.goods.GoodsShelfValidate;
import sparkshop.service.vo.admin.goods.GoodsAddVo;
import sparkshop.service.vo.admin.goods.GoodsEditVo;
import sparkshop.service.vo.admin.goods.GoodsQueryVo;
import sparkshop.service.vo.admin.goods.GoodsVo;

import java.util.Map;

@RequestMapping("admin/goods")
@RestController
@Tag(name = "商品管理")
public class GoodsController {

    @Autowired
    IGoodsService iGoodsService;

    @GetMapping("/index")
    @Operation(summary = "商品列表")
    public AjaxResult<PageResult<GoodsVo>> index(GoodsQueryVo queryVo) {

        return AjaxResult.success(iGoodsService.getGoodsList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加商品")
    public AjaxResult<Object> add(@RequestBody @Valid GoodsAddValidate validate) {

        iGoodsService.addGoods(validate);
        return AjaxResult.success();
    }

    @GetMapping("/add")
    @Operation(summary = "添加商品基础信息")
    public AjaxResult<GoodsAddVo> addInfo() {

        return AjaxResult.success(iGoodsService.getGoodsAddInfo());
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑商品")
    public AjaxResult<Object> edit(@RequestBody @Valid GoodsAddValidate validate) {

        iGoodsService.editGoods(validate);
        return AjaxResult.success();
    }

    @GetMapping("/edit")
    @Operation(summary = "添加商品基础信息")
    public AjaxResult<GoodsEditVo> editInfo(Integer id) {

        return AjaxResult.success(iGoodsService.getGoodsEditInfo(id));
    }

    @PostMapping("/shelf")
    @Operation(summary = "上下架商品")
    public AjaxResult<Object> shelf(@RequestBody @Valid GoodsShelfValidate validate) {

        iGoodsService.shelfGoods(validate);
        return AjaxResult.success();
    }

    @PostMapping("/del")
    @Operation(summary = "删除商品")
    public AjaxResult<Object> del(@RequestBody Map<String, Integer> params) {

        iGoodsService.delGoods(params.get("id"));
        return AjaxResult.success();
    }

    @PostMapping("/recover")
    @Operation(summary = "恢复商品")
    public AjaxResult<Object> recover(@RequestBody Map<String, Integer> params) {

        iGoodsService.removeGoods(params.get("id"));
        return AjaxResult.success();
    }
}