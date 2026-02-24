// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.seckill;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.seckill.ISeckillService;
import sparkshop.service.validate.admin.seckill.SeckillAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillEditValidate;
import sparkshop.service.vo.admin.goods.SeckillActivityGoodsVo;
import sparkshop.service.vo.admin.seckill.SeckillActivityVo;
import sparkshop.service.vo.admin.seckill.SeckillQueryVo;

import java.util.List;

@RestController
@RequestMapping("admin/seckill")
@Tag(name = "秒杀活动管理")
public class SeckillController {

    @Autowired
    ISeckillService iSeckillService;

    @GetMapping("/index")
    @Operation(summary = "秒杀配置")
    public AjaxResult<PageResult<SeckillActivityVo>> index(SeckillQueryVo queryVo) {

        return AjaxResult.success(iSeckillService.getSeckillList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加秒杀")
    public AjaxResult<Object> add(@RequestBody @Valid SeckillAddValidate validate) {

        iSeckillService.addSeckill(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑秒杀")
    public AjaxResult<Object> edit(@RequestBody @Valid SeckillEditValidate validate) {

        iSeckillService.editSeckill(validate);
        return AjaxResult.success();
    }

    @GetMapping("/edit")
    @Operation(summary = "获取秒杀信息")
    public AjaxResult<List<SeckillActivityGoodsVo>> getEditInfo(Integer activityId) {

        return AjaxResult.success(iSeckillService.getActivityInfo(activityId));
    }

    @GetMapping("/del")
    @Operation(summary = "删除秒杀")
    public AjaxResult<Object> del(Integer id) {

        iSeckillService.delSeckill(id);
        return AjaxResult.success();
    }
}
