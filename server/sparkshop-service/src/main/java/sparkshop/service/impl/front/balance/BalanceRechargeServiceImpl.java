// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.balance;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.IpUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.order.OrderOverdue;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserBalanceRecharge;
import sparkshop.service.extend.payment.PayByPlatform;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.PaymentUtils;
import sparkshop.service.intefaces.front.balance.IBalanceRechargeService;
import sparkshop.service.mapper.order.OrderOverdueMapper;
import sparkshop.service.mapper.user.UserBalanceRechargeMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.vo.front.balance.BalanceRechargeRequestVo;
import sparkshop.service.vo.front.balance.BalanceRechargeResponseVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.payment.PaymentCreateRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class BalanceRechargeServiceImpl implements IBalanceRechargeService {

    @Autowired
    private UserBalanceRechargeMapper userBalanceRechargeMapper;

    @Autowired
    private OrderOverdueMapper orderOverdueMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private PaymentUtils paymentUtils;

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    @Autowired
    private PayByPlatform payByPlatform;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 创建余额充值订单
     * @param requestVo 充值请求参数
     * @return 充值响应结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object createRechargeOrder(BalanceRechargeRequestVo requestVo) {
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请登录");
        }

        // 参数验证
        if (requestVo.getAmount() == null || requestVo.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }

        if (StrUtil.isEmpty(requestVo.getPayWay())) {
            throw new BusinessException("请选择支付方式");
        }

        // 获取用户详细信息
        User user = userMapper.selectById(userInfo.getId());
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        // 生成订单号
        String orderNo = ToolUtils.generateOrderNo("B");
        String payNo = ToolUtils.generateOrderNo("B");

        // 获取支付方式映射
        Map<String, Integer> payTypeMap = paymentUtils.getPayTypeMap();
        Integer payWay = payTypeMap.get(requestVo.getPayWay()) != null ? payTypeMap.get(requestVo.getPayWay()) : 1;

        // 创建充值订单
        UserBalanceRecharge rechargeOrder = new UserBalanceRecharge();
        rechargeOrder.setRechargeNo(orderNo);
        rechargeOrder.setPayNo(payNo);
        rechargeOrder.setUserId(userInfo.getId());
        rechargeOrder.setUsername(user.getNickname());
        rechargeOrder.setAmount(requestVo.getAmount());
        rechargeOrder.setPayWay(payWay);
        rechargeOrder.setStatus(1); // 待支付
        rechargeOrder.setCreateTime(LocalDateTime.now());
        userBalanceRechargeMapper.insert(rechargeOrder);

        // 发起支付
        Map<String, String> baseConfig = configHelper.get("base");
        IPaymentService payProvider = paymentServiceFactory.getPaymentService(payWay);
        PaymentCreateRequest payParam = new PaymentCreateRequest();
        payParam.setOutTradeNo(payNo);
        payParam.setClientIp(IpUtils.getIpAddress());
        payParam.setTotalAmount(requestVo.getAmount());
        payParam.setSubject("余额充值");
        payParam.setOpenid(user.getOpenId());
        payParam.setNotifyUrl(paymentUtils.getNotifyUrlMap(baseConfig.get("website_url")).get(requestVo.getPayWay()));
        payParam.setReturnUrl(baseConfig.get("h5_domain") + "/#/pages/mine/balance");
        payParam.setCertPath(uploadPath);

        String platform = StrUtil.isEmpty(IpUtils.getPlatform()) ? "pc" : IpUtils.getPlatform();
        try {

            Map<String, Object> orderParamData = new HashMap<>();
            orderParamData.put("orderParam", payByPlatform.doPay(payProvider, platform, payParam, requestVo.getPayWay()));
            orderParamData.put("orderNo", orderNo);
            return orderParamData;
        } catch (Exception e) {
            throw new BusinessException("支付异常");
        }
    }
}