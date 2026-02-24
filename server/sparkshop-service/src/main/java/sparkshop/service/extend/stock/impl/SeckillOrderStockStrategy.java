// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.stock.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderDetail;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillActivityGoods;
import sparkshop.service.entity.seckill.SeckillOrder;
import sparkshop.service.mapper.order.OrderDetailMapper;
import sparkshop.service.mapper.seckill.SeckillActivityGoodsMapper;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillOrderMapper;
import sparkshop.service.extend.stock.StockStrategy;

/**
 * 秒杀订单库存策略实现
 */
@Slf4j
@Component
public class SeckillOrderStockStrategy implements StockStrategy {

    @Autowired
    private OrderDetailMapper orderDetailMapper;
    
    @Autowired
    private SeckillActivityMapper seckillActivityMapper;
    
    @Autowired
    private SeckillActivityGoodsMapper seckillActivityGoodsMapper;
    
    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Override
    public boolean dealStockAndSales(Order orderInfo) {

        // 查询订单详情
        LambdaQueryWrapper<OrderDetail> detailQueryWrapper = new LambdaQueryWrapper<>();
        detailQueryWrapper.eq(OrderDetail::getOrderId, orderInfo.getId());
        OrderDetail orderDetail = orderDetailMapper.selectOne(detailQueryWrapper);
        
        if (orderDetail == null) {
            return true;
        }
        
        // 查询秒杀订单关联信息
        LambdaQueryWrapper<SeckillOrder> seckillOrderQueryWrapper = new LambdaQueryWrapper<>();
        seckillOrderQueryWrapper.eq(SeckillOrder::getOrderId, orderInfo.getId());
        SeckillOrder seckillOrder = seckillOrderMapper.selectOne(seckillOrderQueryWrapper);
        
        if (seckillOrder == null) {
            return true;
        }
        
        // 查询秒杀活动商品信息
        LambdaQueryWrapper<SeckillActivityGoods> goodsQueryWrapper = new LambdaQueryWrapper<>();
        goodsQueryWrapper.eq(SeckillActivityGoods::getActivityId, seckillOrder.getSeckillId());
        if (!StrUtil.isEmpty(orderDetail.getRule())) {
            goodsQueryWrapper.eq(SeckillActivityGoods::getSku, orderDetail.getRule());
        }
        SeckillActivityGoods seckillActivityGoods = seckillActivityGoodsMapper.selectOne(goodsQueryWrapper);
        
        if (seckillActivityGoods == null || seckillActivityGoods.getStock() <= 0) {
            return true;
        }
        
        // 更新秒杀活动商品库存和销量
        SeckillActivityGoods updateGoods = new SeckillActivityGoods();
        updateGoods.setId(seckillActivityGoods.getId());
        updateGoods.setStock(seckillActivityGoods.getStock() - orderDetail.getCartNum());
        updateGoods.setSales(seckillActivityGoods.getSales() + orderDetail.getCartNum());
        seckillActivityGoodsMapper.updateById(updateGoods);
        
        // 查询秒杀活动信息
        LambdaQueryWrapper<SeckillActivity> seckillQueryWrapper = new LambdaQueryWrapper<>();
        seckillQueryWrapper.eq(SeckillActivity::getId, seckillOrder.getSeckillId());
        SeckillActivity seckillActivity = seckillActivityMapper.selectOne(seckillQueryWrapper);
        
        if (seckillActivity == null || seckillActivity.getStock() <= 0) {
            return true;
        }
        
        // 更新秒杀活动库存和销量
        SeckillActivity updateSeckill = new SeckillActivity();
        updateSeckill.setId(seckillActivity.getId());
        updateSeckill.setStock(seckillActivity.getStock() - orderDetail.getCartNum());
        updateSeckill.setSales(seckillActivity.getSales() + orderDetail.getCartNum());
        updateSeckill.setTotalBuyNum(seckillActivity.getTotalBuyNum() + orderDetail.getCartNum());
        seckillActivityMapper.updateById(updateSeckill);
        
        return false;
    }
}