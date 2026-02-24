// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.seckill.IFrontSeckillService;
import sparkshop.service.vo.front.index.SeckillDetailVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoRequestVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoVo;
import sparkshop.service.vo.front.seckill.SeckillListRequestVo;
import sparkshop.service.vo.front.seckill.SeckillListVo;
import sparkshop.service.vo.front.seckill.SeckillTrailRequestVo;
import sparkshop.service.vo.front.seckill.SeckillTrailVo;

@RestController
@RequestMapping("api/seckill")
@Tag(name = "秒杀接口")
public class SeckillController {

    @Autowired
    private IFrontSeckillService seckillService;

    @GetMapping("/detail")
    @Operation(summary = "获取秒杀商品详情")
    public AjaxResult<SeckillDetailVo> seckillDetail(@RequestParam("seckillId") Integer id) {

        return AjaxResult.success(seckillService.getSeckillDetail(id));
    }

    @PostMapping("/goodsInfo")
    @Operation(summary = "获取秒杀商品信息")
    public AjaxResult<SeckillGoodsInfoVo> getGoodsInfo(@RequestBody SeckillGoodsInfoRequestVo requestVo) {

        return AjaxResult.success(seckillService.getGoodsInfo(requestVo));
    }

    @PostMapping("/trail")
    @Operation(summary = "秒杀订单试算")
    public AjaxResult<SeckillTrailVo> trail(@RequestBody SeckillTrailRequestVo requestVo) {

        return AjaxResult.success(seckillService.trail(requestVo));
    }

    @PostMapping("/createOrder")
    @Operation(summary = "创建秒杀订单")
    public AjaxResult<Object> createOrder(@RequestBody SeckillTrailRequestVo requestVo) {

        return AjaxResult.success(seckillService.createOrder(requestVo));
    }

    @GetMapping("/index")
    @Operation(summary = "秒杀信息列表")
    public AjaxResult<SeckillListVo> getSeckillList(SeckillListRequestVo requestVo) {

        return AjaxResult.success(seckillService.getSeckillList(requestVo));
    }
}
