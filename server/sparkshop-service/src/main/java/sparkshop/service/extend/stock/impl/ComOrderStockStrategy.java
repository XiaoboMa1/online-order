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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderDetail;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.mapper.order.OrderDetailMapper;
import sparkshop.service.extend.stock.StockStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 普通订单库存策略实现
 */
@Slf4j
@Component
public class ComOrderStockStrategy implements StockStrategy {

    @Autowired
    private OrderDetailMapper orderDetailMapper;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    @Override
    public boolean dealStockAndSales(Order orderInfo) {
        boolean stockNotEnough = false;
        
        // 查询订单详情
        LambdaQueryWrapper<OrderDetail> detailQueryWrapper = new LambdaQueryWrapper<>();
        detailQueryWrapper.eq(OrderDetail::getOrderId, orderInfo.getId());
        List<OrderDetail> orderDetails = orderDetailMapper.selectList(detailQueryWrapper);
        
        // 组织数据结构
        Map<Integer, Integer> goods2Num = new HashMap<>();
        Map<Integer, List<Integer>> goods2Rule = new HashMap<>();
        Map<Integer, Integer> rule2Num = new HashMap<>();
        
        for (OrderDetail detail : orderDetails) {
            goods2Num.put(detail.getGoodsId(), detail.getCartNum());
            goods2Rule.computeIfAbsent(detail.getGoodsId(), k -> new ArrayList<>()).add(detail.getRuleId());
            rule2Num.put(detail.getRuleId(), detail.getCartNum());
        }
        
        // 查询商品信息
        LambdaQueryWrapper<Goods> goodsQueryWrapper = new LambdaQueryWrapper<>();
        goodsQueryWrapper.in(Goods::getId, goods2Num.keySet())
                .select(Goods::getId, Goods::getSales, Goods::getSpec, Goods::getStock);
        List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);
        
        for (Goods goods : goodsList) {
            // 单规格商品
            if (goods.getSpec() == 1) {
                if (goods.getStock() < goods2Num.get(goods.getId())) {
                    stockNotEnough = true;
                    break;
                } else {
                    // 更新商品库存和销量
                    Goods updateGoods = new Goods();
                    updateGoods.setId(goods.getId());
                    updateGoods.setStock(goods.getStock() - goods2Num.get(goods.getId()));
                    updateGoods.setSales(goods.getSales() + goods2Num.get(goods.getId()));
                    updateGoods.setUpdateTime(LocalDateTime.now());
                    goodsMapper.updateById(updateGoods);
                }
            } else { // 多规格商品
                // 查询商品规格扩展信息
                LambdaQueryWrapper<GoodsRuleExtend> ruleQueryWrapper = new LambdaQueryWrapper<>();
                ruleQueryWrapper.eq(GoodsRuleExtend::getGoodsId, goods.getId())
                        .in(GoodsRuleExtend::getId, goods2Rule.get(goods.getId()))
                        .select(GoodsRuleExtend::getId, GoodsRuleExtend::getGoodsId, 
                                GoodsRuleExtend::getStock, GoodsRuleExtend::getSales);
                List<GoodsRuleExtend> ruleList = goodsRuleExtendMapper.selectList(ruleQueryWrapper);
                
                int totalSale = 0;
                for (GoodsRuleExtend rule : ruleList) {
                    totalSale += rule2Num.get(rule.getId());
                    
                    if (rule.getStock() < rule2Num.get(rule.getId())) {
                        stockNotEnough = true;
                        break;
                    } else {
                        // 更新规格库存和销量
                        GoodsRuleExtend updateRule = new GoodsRuleExtend();
                        updateRule.setId(rule.getId());
                        updateRule.setStock(rule.getStock() - rule2Num.get(rule.getId()));
                        updateRule.setSales(rule.getSales() + rule2Num.get(rule.getId()));
                        goodsRuleExtendMapper.updateById(updateRule);
                    }
                }
                
                if (stockNotEnough) {
                    break;
                }
                
                // 更新商品总库存和销量
                Goods updateGoods = new Goods();
                updateGoods.setId(goods.getId());
                updateGoods.setStock(goods.getStock() - totalSale);
                updateGoods.setSales(goods.getSales() + totalSale);
                updateGoods.setUpdateTime(LocalDateTime.now());
                goodsMapper.updateById(updateGoods);
            }
        }
        
        return stockNotEnough;
    }
}