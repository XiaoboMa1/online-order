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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.service.entity.order.OrderOverdue;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserBalanceLog;
import sparkshop.service.entity.user.UserBalanceRecharge;
import sparkshop.service.extend.notify.NotifyStrategy;
import sparkshop.service.mapper.order.OrderOverdueMapper;
import sparkshop.service.mapper.user.UserBalanceLogMapper;
import sparkshop.service.mapper.user.UserBalanceRechargeMapper;
import sparkshop.service.mapper.user.UserMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 余额充值支付通知策略实现
 */
@Slf4j
@Component
public class BalanceNotifyStrategyImpl implements NotifyStrategy {

    @Autowired
    private UserBalanceRechargeMapper userBalanceRechargeMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OrderOverdueMapper orderOverdueMapper;
    
    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean dealOrder(JSONObject data, Integer way) {
        try {
            // 开始校验
            String outTradeNo = data.getStr("out_trade_no");
            
            LambdaQueryWrapper<UserBalanceRecharge> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserBalanceRecharge::getPayNo, outTradeNo);
            UserBalanceRecharge orderInfo = userBalanceRechargeMapper.selectOne(queryWrapper);

            if (orderInfo == null) {
                log.error("余额充值订单不存在: {}", outTradeNo);
                return false;
            }

            if (!orderInfo.getStatus().equals(1)) {
                log.error("余额充值订单不可支付: {}", outTradeNo);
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
                UserBalanceRecharge updateOrder = new UserBalanceRecharge();
                updateOrder.setId(orderInfo.getId());
                updateOrder.setStatus(3);
                updateOrder.setThirdNo(thirdCode);
                updateOrder.setReturnMsg(data.toString());
                updateOrder.setUpdateTime(LocalDateTime.now());
                userBalanceRechargeMapper.updateById(updateOrder);
                
                return false;
            }

            // 校验支付金额
            if (payAmount.compareTo(orderInfo.getAmount()) != 0) {
                // 金额不匹配，更新订单状态
                UserBalanceRecharge updateOrder = new UserBalanceRecharge();
                updateOrder.setId(orderInfo.getId());
                updateOrder.setStatus(3);
                updateOrder.setThirdNo(thirdCode);
                updateOrder.setReturnMsg(data.toString());
                updateOrder.setUpdateTime(LocalDateTime.now());
                userBalanceRechargeMapper.updateById(updateOrder);
                
                return false;
            }

            // 查询用户信息并加锁
            User userInfo = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                    .eq(User::getId, orderInfo.getUserId())
            );

            if (userInfo == null) {
                log.error("用户不存在: {}", orderInfo.getUserId());
                return false;
            }

            // 变更订单状态
            UserBalanceRecharge updateOrder = new UserBalanceRecharge();
            updateOrder.setId(orderInfo.getId());
            updateOrder.setStatus(2);
            updateOrder.setThirdNo(thirdCode);
            updateOrder.setReturnMsg(data.toString());
            updateOrder.setUpdateTime(LocalDateTime.now());
            userBalanceRechargeMapper.updateById(updateOrder);

            // 记录余额变动记录
            UserBalanceLog balanceLog = new UserBalanceLog();
            balanceLog.setType(4);
            balanceLog.setUserId(orderInfo.getUserId());
            balanceLog.setBalance(orderInfo.getAmount());
            balanceLog.setOrderId(orderInfo.getId());
            balanceLog.setOrderNo(orderInfo.getRechargeNo());
            balanceLog.setRemark("余额充值");
            balanceLog.setCreateTime(LocalDateTime.now());
            userBalanceLogMapper.insert(balanceLog);

            // 增加可用余额
            userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                    .eq(User::getId, orderInfo.getUserId())
                    .setSql("balance = balance + " + orderInfo.getAmount())
            );

            return true;
        } catch (Exception e) {
            log.error("余额充值回调错误: ", e);
            throw e;
        }
    }
}