// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.payment.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.order.Order;
import sparkshop.service.entity.order.OrderPayLog;
import sparkshop.service.entity.order.OrderStatusChange;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserBalanceLog;
import sparkshop.service.extend.stock.StockProvider;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.mapper.order.OrderDetailMapper;
import sparkshop.service.mapper.order.OrderMapper;
import sparkshop.service.mapper.order.OrderPayLogMapper;
import sparkshop.service.mapper.order.OrderStatusChangeMapper;
import sparkshop.service.mapper.user.UserBalanceLogMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

import java.time.LocalDateTime;

/**
 * 余额支付
 */
@Slf4j
@Service
public class BalanceServiceImpl implements IPaymentService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    
    @Autowired
    private OrderPayLogMapper orderPayLogMapper;
    
    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserBalanceLogMapper userBalanceLogMapper;
    
    @Autowired
    private StockProvider stockProvider;

    /**
     * 执行余额支付
     * @param request PaymentCreateRequest
     * @return String
     */
    @Transactional(rollbackFor = Exception.class)
    public String pay(PaymentCreateRequest request) {

        try {
            // 查询订单
            LambdaQueryWrapper<Order> orderQueryWrapper = new LambdaQueryWrapper<>();
            orderQueryWrapper.eq(Order::getPayOrderNo, request.getOutTradeNo())
                    .eq(Order::getIsDel, 1)
                    .eq(Order::getStatus, 2);
            Order orderInfo = orderMapper.selectOne(orderQueryWrapper);

            if (orderInfo == null) {
                throw new BusinessException(-2, "订单信息异常");
            }

            // 查询用户信息并加锁
            LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(User::getId, orderInfo.getUserId());
            User userInfo = userMapper.selectOne(userQueryWrapper);
            
            if (request.getTotalAmount().compareTo(userInfo.getBalance()) > 0) {
                throw new BusinessException(-3, "您的余额不足以支付该订单");
            }

            // 1、扣减商品库存、维护销量
            boolean stockNotEnough = stockProvider.getStrategy(orderInfo.getType()).dealStockAndSales(orderInfo);
            int status = 3;
            if (stockNotEnough) {
                status = 9;
            }

            // 2、维护订单状态
            orderInfo.setPayStatus(2);
            orderInfo.setStatus(status);
            orderInfo.setThirdCode("");
            orderInfo.setReturnMsg("");
            orderInfo.setPayTime(LocalDateTime.now());
            orderInfo.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(orderInfo);

            // 3、记录支付日志
            LambdaQueryWrapper<OrderPayLog> payLogQueryWrapper = new LambdaQueryWrapper<>();
            payLogQueryWrapper.eq(OrderPayLog::getOrderId, orderInfo.getId())
                    .eq(OrderPayLog::getPayOrderNo, request.getOutTradeNo());
            OrderPayLog payLog = orderPayLogMapper.selectOne(payLogQueryWrapper);
            if (payLog != null) {
                payLog.setStatus(2);
                payLog.setUpdateTime(LocalDateTime.now());
                orderPayLogMapper.updateById(payLog);
            }

            // 4、维护状态变更日志
            OrderStatusChange orderStatusChange = new OrderStatusChange();
            orderStatusChange.setOrderId(orderInfo.getId());
            orderStatusChange.setOriginalStatus(2);
            orderStatusChange.setNewStatus(status);
            orderStatusChange.setMsg("订单支付成功");
            orderStatusChange.setCreateTime(LocalDateTime.now());
            orderStatusChangeMapper.insert(orderStatusChange);

            // 5、扣除用户余额
            userInfo.setBalance(userInfo.getBalance().subtract(request.getTotalAmount()));
            userMapper.updateById(userInfo);

            // 6、记录余额变动日志
            UserBalanceLog balanceLog = new UserBalanceLog();
            balanceLog.setType(1);
            balanceLog.setUserId(orderInfo.getUserId());
            balanceLog.setBalance(request.getTotalAmount().negate());
            balanceLog.setOrderId(orderInfo.getId());
            balanceLog.setOrderNo(orderInfo.getOrderNo());
            balanceLog.setRemark("购买消耗");
            balanceLog.setCreateTime(LocalDateTime.now());
            userBalanceLogMapper.insert(balanceLog);

            return orderInfo.getOrderNo();
        } catch (Exception e) {
            log.error("余额支付异常: {}", request.getOutTradeNo(), e);
            throw new BusinessException(-1, "系统异常");
        }
    }
    

    @Override
    public String createPcQrOrder(PaymentCreateRequest request) throws Exception {
        return pay(request);
    }

    @Override
    public String createH5Order(PaymentCreateRequest request) throws Exception {
        return pay(request);
    }

    @Override
    public String createMiniProgramOrder(PaymentCreateRequest request) throws Exception {
        return pay(request);
    }

    @Override
    public String createAppOrder(PaymentCreateRequest request) throws Exception {
        return pay(request);
    }

    @Override
    public String refund(RefundRequest request) {

        try {
            // 查询订单信息获取用户ID
            LambdaQueryWrapper<Order> orderQueryWrapper = new LambdaQueryWrapper<>();
            orderQueryWrapper.eq(Order::getPayOrderNo, request.getOutTradeNo());
            Order orderInfo = orderMapper.selectOne(orderQueryWrapper);
            
            if (orderInfo == null) {
                throw new BusinessException(-2, "订单信息异常");
            }
            
            // 查询用户信息
            LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.select(User::getId, User::getBalance);
            userQueryWrapper.eq(User::getId, orderInfo.getUserId());
            User userInfo = userMapper.selectOne(userQueryWrapper);
            
            // 增加用户余额
            userInfo.setBalance(userInfo.getBalance().add(request.getRefundAmount()));
            userMapper.updateById(userInfo);
            
            // 写入余额变动记录
            UserBalanceLog balanceLog = new UserBalanceLog();
            balanceLog.setType(2); // 退款退回
            balanceLog.setUserId(orderInfo.getUserId());
            balanceLog.setBalance(request.getRefundAmount());
            balanceLog.setOrderId(orderInfo.getId());
            balanceLog.setOrderNo(orderInfo.getOrderNo());
            balanceLog.setRemark("退款退回");
            balanceLog.setCreateTime(LocalDateTime.now());
            userBalanceLogMapper.insert(balanceLog);
            
            return "退款成功";
        } catch (Exception e) {
            log.error("系统退款异常: " + request.getOutRefundNo(), e);
            throw new BusinessException(-1, "系统异常: " + e.getMessage());
        }
    }
}
