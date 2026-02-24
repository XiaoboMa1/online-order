// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.notify.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderPayLog;
import sparkshop.service.entity.order.OrderStatusChange;
import sparkshop.service.extend.notify.NotifyStrategy;
import sparkshop.service.extend.stock.StockProvider;
import sparkshop.service.mapper.order.OrderMapper;
import sparkshop.service.mapper.order.OrderPayLogMapper;
import sparkshop.service.mapper.order.OrderStatusChangeMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 普通订单支付通知策略实现
 */
@Slf4j
@Component
public class OrderNotifyStrategyImpl implements NotifyStrategy {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderPayLogMapper orderPayLogMapper;
    
    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;
    
    @Autowired
    private StockProvider stockProvider;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean dealOrder(JSONObject data, Integer way) {
        try {
            // 开始校验
            String outTradeNo = data.getStr("out_trade_no");
            
            LambdaQueryWrapper<Order> orderQueryWrapper = new LambdaQueryWrapper<>();
            orderQueryWrapper.eq(Order::getPayOrderNo, outTradeNo)
                    .eq(Order::getIsDel, 1);
            Order orderInfo = orderMapper.selectOne(orderQueryWrapper);

            if (orderInfo == null) {
                log.error("订单不存在: {}", outTradeNo);
                return false;
            }

            // 如果支付状态不是待支付，直接返回
            if (!orderInfo.getPayStatus().equals(1)) {
                // 更新支付状态为异常
                Order updateOrder = new Order();
                updateOrder.setId(orderInfo.getId());
                updateOrder.setPayStatus(6);
                updateOrder.setThirdCode(data.getStr("transaction_id"));
                updateOrder.setReturnMsg(data.toString());
                updateOrder.setPayTime(LocalDateTime.now());
                updateOrder.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(updateOrder);

                // 更新支付日志状态
                LambdaQueryWrapper<OrderPayLog> payLogQueryWrapper = new LambdaQueryWrapper<>();
                payLogQueryWrapper.eq(OrderPayLog::getOrderId, orderInfo.getId())
                        .eq(OrderPayLog::getPayOrderNo, outTradeNo);
                OrderPayLog updatePayLog = new OrderPayLog();
                updatePayLog.setStatus(6);
                updatePayLog.setUpdateTime(LocalDateTime.now());
                orderPayLogMapper.update(updatePayLog, payLogQueryWrapper);
                
                return false;
            }

            // 根据支付方式处理金额和交易状态
            BigDecimal payAmount;
            String thirdCode;
            boolean tradeRes;

            if (way == 2) { // 支付宝
                payAmount = new BigDecimal(data.getStr("total_amount"));
                thirdCode = data.getStr("trade_no");
                tradeRes = "TRADE_SUCCESS".equals(data.getStr("trade_status")) || 
                          "TRADE_FINISHED".equals(data.getStr("trade_status"));
            } else { // 微信
                JSONObject amountObj = data.getJSONObject("amount");
                payAmount = new BigDecimal(amountObj.getStr("total")).divide(new BigDecimal(100));
                thirdCode = data.getStr("transaction_id");
                tradeRes = "SUCCESS".equals(data.getStr("trade_state"));
            }

            if (!tradeRes) {
                // 支付失败，更新订单状态
                Order updateOrder = new Order();
                updateOrder.setId(orderInfo.getId());
                updateOrder.setPayStatus(5);
                updateOrder.setThirdCode(thirdCode);
                updateOrder.setReturnMsg(data.toString());
                updateOrder.setPayTime(LocalDateTime.now());
                updateOrder.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(updateOrder);

                // 更新支付日志状态
                LambdaQueryWrapper<OrderPayLog> payLogQueryWrapper = new LambdaQueryWrapper<>();
                payLogQueryWrapper.eq(OrderPayLog::getOrderId, orderInfo.getId())
                        .eq(OrderPayLog::getPayOrderNo, outTradeNo);
                OrderPayLog updatePayLog = new OrderPayLog();
                updatePayLog.setStatus(5);
                updatePayLog.setUpdateTime(LocalDateTime.now());
                orderPayLogMapper.update(updatePayLog, payLogQueryWrapper);
                
                return false;
            }

            // 校验支付金额
            if (payAmount.compareTo(orderInfo.getPayPrice()) != 0) {
                // 金额不匹配，更新订单状态
                Order updateOrder = new Order();
                updateOrder.setId(orderInfo.getId());
                updateOrder.setPayStatus(5);
                updateOrder.setThirdCode(thirdCode);
                updateOrder.setReturnMsg(data.toString());
                updateOrder.setPayTime(LocalDateTime.now());
                updateOrder.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(updateOrder);

                // 更新支付日志状态
                LambdaQueryWrapper<OrderPayLog> payLogQueryWrapper = new LambdaQueryWrapper<>();
                payLogQueryWrapper.eq(OrderPayLog::getOrderId, orderInfo.getId())
                        .eq(OrderPayLog::getPayOrderNo, outTradeNo);
                OrderPayLog updatePayLog = new OrderPayLog();
                updatePayLog.setStatus(5);
                updatePayLog.setUpdateTime(LocalDateTime.now());
                orderPayLogMapper.update(updatePayLog, payLogQueryWrapper);
                
                return false;
            }

            // 扣减商品库存、维护销量
            boolean stockNotEnough = stockProvider.getStrategy(orderInfo.getType()).dealStockAndSales(orderInfo);
            int status = 3;
            if (stockNotEnough) {
                status = 9;
            }

            // 维护订单状态
            Order updateOrder = new Order();
            updateOrder.setId(orderInfo.getId());
            updateOrder.setPayStatus(2);
            updateOrder.setStatus(status);
            updateOrder.setThirdCode(thirdCode);
            updateOrder.setReturnMsg(data.toString());
            updateOrder.setPayTime(LocalDateTime.now());
            updateOrder.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(updateOrder);

            // 记录支付日志
            LambdaQueryWrapper<OrderPayLog> payLogQueryWrapper = new LambdaQueryWrapper<>();
            payLogQueryWrapper.eq(OrderPayLog::getOrderId, orderInfo.getId())
                    .eq(OrderPayLog::getPayOrderNo, outTradeNo);
            OrderPayLog updatePayLog = new OrderPayLog();
            updatePayLog.setStatus(2);
            updatePayLog.setUpdateTime(LocalDateTime.now());
            orderPayLogMapper.update(updatePayLog, payLogQueryWrapper);

            // 维护状态变更日志
            OrderStatusChange orderStatusChange = new OrderStatusChange();
            orderStatusChange.setOrderId(orderInfo.getId());
            orderStatusChange.setOriginalStatus(2);
            orderStatusChange.setNewStatus(status);
            orderStatusChange.setMsg("订单支付成功");
            orderStatusChange.setCreateTime(LocalDateTime.now());
            orderStatusChangeMapper.insert(orderStatusChange);

            return true;
        } catch (Exception e) {
            log.error("支付回调异常：", e);
            throw e;
        }
    }
}