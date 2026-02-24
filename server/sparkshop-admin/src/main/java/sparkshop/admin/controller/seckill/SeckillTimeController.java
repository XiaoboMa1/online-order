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
import sparkshop.service.intefaces.admin.seckill.ISeckillTimeService;
import sparkshop.service.validate.admin.seckill.SeckillTimeAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillTimeEditValidate;
import sparkshop.service.vo.admin.seckill.SeckillTimeVo;
import sparkshop.service.vo.common.ComQueryVo;

@RestController
@RequestMapping("admin/seckillTime")
@Tag(name = "秒杀时间管理")
public class SeckillTimeController {

    @Autowired
    ISeckillTimeService iSeckillTimeService;

    @GetMapping("/index")
    @Operation(summary = "秒杀时间配置")
    public AjaxResult<PageResult<SeckillTimeVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iSeckillTimeService.getSeckillTimeList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加秒杀时间配置")
    public AjaxResult<Object> add(@RequestBody @Valid SeckillTimeAddValidate validate) {

        iSeckillTimeService.addSeckillTime(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑秒杀时间配置")
    public AjaxResult<Object> edit(@RequestBody @Valid SeckillTimeEditValidate validate) {

        iSeckillTimeService.editSeckillTime(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除时间配置")
    public AjaxResult<Object> del(Integer id) {

        iSeckillTimeService.delSeckillTime(id);
        return AjaxResult.success();
    }
}
