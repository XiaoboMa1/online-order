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
import sparkshop.service.intefaces.admin.goods.IGoodsRuleService;
import sparkshop.service.validate.admin.goods.GoodsRuleTplValidate;
import sparkshop.service.vo.admin.goods.GoodsRuleQueryVo;
import sparkshop.service.vo.admin.goods.GoodsRuleReturnVo;
import sparkshop.service.vo.admin.goods.GoodsRuleTplVo;

@RestController
@RequestMapping("admin/goodsRule")
@Tag(name = "商品规格管理")
public class GoodsRuleController {

    @Autowired
    IGoodsRuleService iGoodsRuleService;

    @GetMapping("/index")
    @Operation(summary = "商品规格列表")
    public AjaxResult<PageResult<GoodsRuleTplVo>> index(GoodsRuleQueryVo vo) {

        return AjaxResult.success(iGoodsRuleService.getRuleList(vo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加商品规格")
    public AjaxResult<Object> add(@RequestBody @Valid GoodsRuleTplValidate validate) {

        iGoodsRuleService.addGoodRule(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑商品规格")
    public AjaxResult<Object> edit(@RequestBody @Valid GoodsRuleTplValidate validate) {

        iGoodsRuleService.editGoodRule(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除规格")
    public AjaxResult<Object> del(Integer id) {

        iGoodsRuleService.delGoodRule(id);
        return AjaxResult.success();
    }

    @GetMapping("/getRuleByGoodsId")
    @Operation(summary = "根据商品id获取规格")
    public AjaxResult<GoodsRuleReturnVo> getRuleByGoodsId(Integer goodsId) {

        return AjaxResult.success(iGoodsRuleService.getRuleByGoodsId(goodsId));
    }
}
