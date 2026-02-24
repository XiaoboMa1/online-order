// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.order;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.OrderConfigEnum;
import sparkshop.common.enums.OrderStatusEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.order.*;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.entity.user.UserExperienceLog;
import sparkshop.service.helper.AdminUserHelper;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.intefaces.admin.order.IRefundOrderService;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.mapper.order.*;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.mapper.coupon.CouponMapper;
import sparkshop.service.mapper.user.UserExperienceLogMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillActivityGoods;
import sparkshop.service.entity.seckill.SeckillOrder;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillActivityGoodsMapper;
import sparkshop.service.mapper.seckill.SeckillOrderMapper;
import sparkshop.service.vo.admin.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.payment.RefundRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class RefundOrderServiceImpl implements IRefundOrderService {

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private OrderPayLogMapper orderPayLogMapper;

    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private AdminUserHelper adminUserHelper;

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private UserExperienceLogMapper userExperienceLogMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Autowired
    private SeckillActivityGoodsMapper seckillActivityGoodsMapper;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 获取退款列表
     * @param queryVo 查询参数
     * @return 退款列表
     */
    @Override
    public PageResult<RefundOrderVo> getRefundList(RefundOrderQueryVo queryVo) {
        long limit = queryVo.getLimit();
        Integer status = queryVo.getStatus();
        List<String> createTime = queryVo.getCreate_time();

        QueryWrapper<OrderRefund> where = new QueryWrapper<>();
        if (status != null && status != 0) {
            where.eq("status", status);
        }

        if (createTime != null && createTime.size() == 2) {
            where.between("create_time", createTime.get(0) + " 00:00:00", createTime.get(1) + " 23:59:59");
        }

        if (StrUtil.isNotEmpty(queryVo.getOrder_no())) {
            where.eq("refund_order_no", queryVo.getOrder_no().trim());
        }

        // 使用 OrderConfigEnum 中的配置替代 configHelper
        Map<Integer, String> refundPass = OrderConfigEnum.REFUND_ORDER_STATUS;
        Map<Integer, String> refundStep = OrderConfigEnum.REFUND_STEP;
        Map<Integer, String> refundGoodsStep = OrderConfigEnum.REFUND_GOODS_STEP;

        Page<OrderRefund> orderRefundPage = orderRefundMapper.selectPage(new Page<>(queryVo.getPage(), limit), where);
        List<RefundOrderVo> refundOrderVoList = new ArrayList<>();

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        
        for (OrderRefund item : orderRefundPage.getRecords()) {
            RefundOrderVo refundOrderVo = new RefundOrderVo();
            BeanUtils.copyProperties(item, refundOrderVo);
            
            refundOrderVo.setStatusTxt(refundPass.getOrDefault(item.getStatus(), ""));
            if (item.getRefundType() == 1) {
                refundOrderVo.setStepTxt(refundStep.getOrDefault(item.getStep(), ""));
            } else if (item.getRefundType() == 2) {
                refundOrderVo.setStepTxt(refundGoodsStep.getOrDefault(item.getStep(), ""));
            }

            // 处理退款图片
            if (StrUtil.isNotEmpty(item.getRefundImg())) {
                List<sparkshop.service.vo.admin.goods.GoodsImageItemVo> imageList = imagesHelper.getGoodsImageList(item.getRefundImg(), storeDomain);
                refundOrderVo.setRefundImg(JSONUtil.toJsonStr(imageList));
            }

            // 解析申请退款数据
            if (StrUtil.isNotEmpty(item.getApplyRefundData())) {
                Map<String, Object> applyRefundData = JSONUtil.parseObj(item.getApplyRefundData());
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyRefundData.get("orderNumData");
                
                List<Integer> orderDetailIds = new ArrayList<>();
                Map<Integer, Integer> ids2Num = new HashMap<>();
                for (Map<String, Object> vo : orderNumData) {
                    orderDetailIds.add((Integer) vo.get("orderDetailId"));
                    ids2Num.put((Integer) vo.get("orderDetailId"), (Integer) vo.get("num"));
                }

                QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
                detailQuery.in("id", orderDetailIds);
                List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

                List<OrderDetailVo> orderDetailVoList = new ArrayList<>();
                for (OrderDetail vo : detailList) {
                    OrderDetailVo orderDetailVo = new OrderDetailVo();
                    BeanUtils.copyProperties(vo, orderDetailVo);
                    orderDetailVo.setApplyRefundNum(ids2Num.get(vo.getId()));
                    // 使用imagesHelper处理商品logo
                    orderDetailVo.setLogo(imagesHelper.getGoodsLogoStr(vo.getLogo(), storeDomain));
                    orderDetailVoList.add(orderDetailVo);
                }

                refundOrderVo.setDetail(orderDetailVoList);
            }

            refundOrderVoList.add(refundOrderVo);
        }

        // 待审批数量
        long unCheck = orderRefundMapper.selectCount(new QueryWrapper<OrderRefund>().eq("status", 1));
        Map<String, Object> extra = new HashMap<>();
        extra.put("unCheck", unCheck);

        return PageResult.iPageHandle(orderRefundPage.getTotal(), queryVo.getPage(), limit, refundOrderVoList, extra);
    }

    /**
     * 获取退款详情
     * @param orderId 订单ID
     * @param refundId 退款ID
     * @return 退款详情
     */
    @Override
    public RefundOrderDetailVo getRefundDetail(Integer orderId, Integer refundId) {
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.eq("id", orderId);
        Order order = orderMapper.selectOne(orderQuery);

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 查询订单详情、用户、地址信息
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", orderId);
        List<OrderDetail> orderDetailList = orderDetailMapper.selectList(detailQuery);

        QueryWrapper<User> userQuery = new QueryWrapper<>();
        userQuery.eq("id", order.getUserId());
        User user = userMapper.selectOne(userQuery);

        QueryWrapper<OrderAddress> addressQuery = new QueryWrapper<>();
        addressQuery.eq("order_id", orderId);
        OrderAddress orderAddress = orderAddressMapper.selectOne(addressQuery);

        // 构建订单信息
        OrderDetailInfoVo info = new OrderDetailInfoVo();
        BeanUtils.copyProperties(order, info);
        
        List<OrderDetailVo> detailVoList = new ArrayList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (OrderDetail detail : orderDetailList) {
            OrderDetailVo detailVo = new OrderDetailVo();
            BeanUtils.copyProperties(detail, detailVo);
            detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
            detailVoList.add(detailVo);
        }
        info.setDetail(detailVoList);

        if (user != null) {
            UserSimpleDataVo userVo = new UserSimpleDataVo();
            BeanUtils.copyProperties(user, userVo);
            info.setUser(userVo);
        }

        if (orderAddress != null) {
            OrderAddressVo addressVo = new OrderAddressVo();
            BeanUtils.copyProperties(orderAddress, addressVo);
            info.setAddress(addressVo);
        }

        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", refundId);
        OrderRefund refundOrder = orderRefundMapper.selectOne(refundQuery);
        
        if (refundOrder == null) {
            throw new BusinessException("退款信息不存在");
        }

        RefundOrderDetailVo.RefundInfoVo refundInfoVo = new RefundOrderDetailVo.RefundInfoVo();
        BeanUtils.copyProperties(refundOrder, refundInfoVo);
        
        // 处理退款图片
        if (StrUtil.isNotEmpty(refundOrder.getRefundImg())) {
            List<sparkshop.service.vo.admin.goods.GoodsImageItemVo> imageList = imagesHelper.getGoodsImageList(refundOrder.getRefundImg(), storeDomain);
            refundInfoVo.setRefundImg(JSONUtil.toJsonStr(imageList));
        }

        // 使用 OrderConfigEnum 中的配置替代 configHelper
        Map<Integer, String> refundStep = OrderConfigEnum.REFUND_STEP;
        Map<Integer, String> refundGoodsStep = OrderConfigEnum.REFUND_GOODS_STEP;
        Map<Integer, String> refundPass = OrderConfigEnum.REFUND_STATUS;
        
        if (refundOrder.getRefundType() == 1) {
            refundInfoVo.setStepTxt(refundStep.getOrDefault(refundOrder.getStep(), ""));
        } else {
            refundInfoVo.setStepTxt(refundGoodsStep.getOrDefault(refundOrder.getStep(), ""));
        }
        
        refundInfoVo.setStatusTxt(refundPass.getOrDefault(refundOrder.getStatus(), ""));

        // 构建返回数据
        RefundOrderDetailVo result = new RefundOrderDetailVo();
        result.setInfo(info);
        result.setRefund(refundInfoVo);
        
        // 设置订单状态和支付方式
        Map<Integer, String> statusMap = new HashMap<>();
        for (OrderStatusEnum instance : OrderStatusEnum.values()) {
            statusMap.put(instance.getCode(), instance.getMsg());
        }
        result.setStatus(statusMap);

        Map<Integer, String> payWayMap = new HashMap<>();
        payWayMap.put(1, "微信支付");
        payWayMap.put(2, "支付宝");
        payWayMap.put(3, "余额支付");
        result.setPayWay(payWayMap);

        return result;
    }

    /**
     * 审核退货
     * @param param 审核参数
     */
    @Override
    public void checkRefundGoods(RefundCheckVo param) {
        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", param.getId());
        OrderRefund refundInfo = orderRefundMapper.selectOne(refundQuery);

        if (refundInfo == null) {
            throw new BusinessException("该退款申请不存在");
        }

        if (!refundInfo.getStatus().equals(1)) {
            throw new BusinessException("该订单状态异常");
        }

        // 同意退款退货
        if (param.getStatus().equals(1)) {
            OrderRefund updateRefund = new OrderRefund();
            updateRefund.setId(param.getId());
            updateRefund.setStep(refundInfo.getStep() + 1);
            updateRefund.setUpdateTime(LocalDateTime.now());
            orderRefundMapper.updateById(updateRefund);
        } else { // 不同意退款退货
            OrderRefund updateRefund = new OrderRefund();
            updateRefund.setId(param.getId());
            updateRefund.setStatus(3);
            updateRefund.setUpdateTime(LocalDateTime.now());
            orderRefundMapper.updateById(updateRefund);
        }
    }

    /**
     * 审核退款
     * @param param 审核参数
     * @return 审核结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> checkRefundMoney(RefundCheckVo param) {
        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", param.getId());
        OrderRefund refundInfo = orderRefundMapper.selectOne(refundQuery);

        if (refundInfo == null) {
            throw new BusinessException("该退款申请不存在");
        }

        if (!refundInfo.getStatus().equals(1)) {
            throw new BusinessException("该退款申请状态异常无法完成退款");
        }

        Map<String, Object> result;
        // 同意退款
        if (param.getStatus().equals(1)) {
            result = agreeRefund(param, refundInfo);
        } else { // 不同意退款
            result = denyRefund(param, refundInfo);
        }

        return result;
    }

    /**
     * 不同意退款
     * @param param 审核参数
     * @param refundInfo 退款信息
     * @return 操作结果
     */
    private Map<String, Object> denyRefund(RefundCheckVo param, OrderRefund refundInfo) {
        if (StrUtil.isEmpty(param.getRefundReason())) {
            throw new BusinessException("拒绝原因不能为空");
        }

        // 更新订单退款状态
        Order updateOrder = new Order();
        updateOrder.setId(refundInfo.getOrderId());
        updateOrder.setRefundStatus(1);
        updateOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);

        // 更新退款订单
        OrderRefund updateRefund = new OrderRefund();
        updateRefund.setId(param.getId());
        updateRefund.setStatus(3);
        updateRefund.setStep(refundInfo.getStep() + 1);
        updateRefund.setUnrefundReason(param.getRefundReason());
        updateRefund.setRefundedTime(LocalDateTime.now());
        updateRefund.setUpdateTime(LocalDateTime.now());
        orderRefundMapper.updateById(updateRefund);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "操作成功");
        return result;
    }

    /**
     * 同意退款
     * @param param 审核参数
     * @param refundInfo 退款信息
     * @return 操作结果
     */
    private Map<String, Object> agreeRefund(RefundCheckVo param, OrderRefund refundInfo) {
        // 查询对应的订单信息
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.eq("id", refundInfo.getOrderId());
        Order orderInfo = orderMapper.selectOne(orderQuery);

        if (orderInfo == null) {
            throw new BusinessException("订单信息不存在");
        }

        boolean orderClose = false;
        if (refundInfo.getRefundWay() == 1) { // 整单退
            orderClose = true;
        }

        try {
            // 更新退款订单
            OrderRefund updateRefund = new OrderRefund();
            updateRefund.setId(param.getId());
            updateRefund.setStep(refundInfo.getStep() + 1);
            updateRefund.setRefundedPrice(param.getRefundPrice()); // 申请退款金额
            updateRefund.setRefundedTime(LocalDateTime.now());
            updateRefund.setStatus(2);
            updateRefund.setUpdateTime(LocalDateTime.now());
            orderRefundMapper.updateById(updateRefund);

            // 更新订单 3:已退款 4:部分退款
            Order updateOrder = new Order();
            updateOrder.setId(refundInfo.getOrderId());
            updateOrder.setRefundedPrice(param.getRefundPrice());
            updateOrder.setRefundedNum(refundInfo.getRefundNum());
            updateOrder.setPayStatus(orderClose ? 3 : 4);
            updateOrder.setRefundStatus(3);
            updateOrder.setUpdateTime(LocalDateTime.now());

            // 如果订单全部关闭
            if (orderClose) {
                updateOrder.setCloseTime(LocalDateTime.now()); // 关闭时间
                updateOrder.setStatus(8); // 关闭
                changeStatusAndUpdateCoupon(orderInfo);
            }

            // 如果是部分退款
            if (refundInfo.getRefundWay() == 2) {
                // 开始拆单
                splitOrder(orderInfo, refundInfo);
            } else { // 退整体
                // 退经验值
                if (orderInfo.getExperience() != null && orderInfo.getExperience() > 0) {
                    calcUserVip(orderInfo, orderInfo.getExperience());
                    updateOrder.setExperience(0); // 把赠送的经验值全部清空
                }

                orderMapper.updateById(updateOrder);

                // 更新退款详情
                QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
                detailQuery.eq("order_id", refundInfo.getOrderId());
                List<OrderDetail> orderDetailList = orderDetailMapper.selectList(detailQuery);
                int detailCount = orderDetailList.size();

                for (int i = 0; i < orderDetailList.size(); i++) {
                    OrderDetail vo = orderDetailList.get(i);
                    OrderDetail updateDetail = new OrderDetail();
                    updateDetail.setId(vo.getId());
                    
                    BigDecimal refundedPrice;
                    // 仅有一个种类的商品
                    if (detailCount == 1) {
                        refundedPrice = param.getRefundPrice();
                    } else {
                        // 如果是最后一个
                        if ((i + 1) == detailCount) {
                            refundedPrice = vo.getPrice().multiply(new BigDecimal(vo.getCartNum()))
                                    .subtract(vo.getCouponAmount())
                                    .subtract(vo.getVipDiscount())
                                    .add(orderInfo.getPayPostage());
                        } else {
                            refundedPrice = vo.getPrice().multiply(new BigDecimal(vo.getCartNum()))
                                    .subtract(vo.getCouponAmount())
                                    .subtract(vo.getVipDiscount());
                        }
                    }

                    updateDetail.setRefundedPrice(refundedPrice);
                    updateDetail.setRefundedNum(new BigDecimal(vo.getCartNum()));
                    orderDetailMapper.updateById(updateDetail);
                }
            }

            // 记录支付记录
            OrderPayLog orderPayLog = new OrderPayLog();
            orderPayLog.setOrderId(refundInfo.getOrderId());
            orderPayLog.setPayWay(orderInfo.getPayWay());
            orderPayLog.setPayOrderNo(orderInfo.getPayOrderNo());
            orderPayLog.setStatus(orderClose ? 3 : 4);
            orderPayLog.setCreateTime(LocalDateTime.now());
            orderPayLogMapper.insert(orderPayLog);

            // 原路退回金额 - 这里需要根据实际支付方式实现
            IPaymentService payProvider = paymentServiceFactory.getPaymentService(orderInfo.getPayWay());
            BigDecimal payPrice = orderInfo.getPayPrice();
            if (orderInfo.getPid() != 0) {
                Order orderData = orderMapper.selectOne(new QueryWrapper<Order>()
                        .eq("pay_order_no", orderInfo.getPayOrderNo()).orderByDesc("id"));
                payPrice = orderData.getPayPrice();
            }

            RefundRequest request = new RefundRequest();
            request.setOutRefundNo(refundInfo.getRefundOrderNo());
            request.setOutTradeNo(orderInfo.getPayOrderNo());
            request.setRefundAmount(param.getRefundPrice());
            request.setPayPrice(payPrice);
            request.setCertPath(uploadPath);
            Object refundRes = payProvider.refund(request);

            OrderRefund updateRefundResult = new OrderRefund();
            updateRefundResult.setId(param.getId());
            updateRefundResult.setThirdReturnMsg(JSONUtil.toJsonStr(refundRes));
            orderRefundMapper.updateById(updateRefundResult);

            // 退还库存
            giveBackSaleAndStore(refundInfo, orderInfo);

            // 处理退款后事件
            // TODO: 实现退款后事件处理

            Map<String, Object> result = new HashMap<>();
            result.put("code", 0);
            result.put("msg", "操作成功");
            result.put("data", refundRes);
            return result;

        } catch (Exception e) {
            log.error("退款处理失败", e);
            throw new BusinessException("退款处理失败：" + e.getMessage());
        }
    }

    /**
     * 记录订单状态并且更新优惠券状态
     * @param orderInfo 订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    private void changeStatusAndUpdateCoupon(Order orderInfo) {
        // 维护状态变更日志
        OrderStatusChange orderStatusChange = new OrderStatusChange();
        orderStatusChange.setOrderId(orderInfo.getId());
        orderStatusChange.setOriginalStatus(orderInfo.getStatus());
        orderStatusChange.setNewStatus(8);
        orderStatusChange.setMsg("订单退款");
        orderStatusChange.setCreateTime(LocalDateTime.now());
        orderStatusChangeMapper.insert(orderStatusChange);

        // 如果存在消耗的优惠券，则退回优惠券
        QueryWrapper<CouponReceiveLog> couponQuery = new QueryWrapper<>();
        couponQuery.eq("order_id", orderInfo.getId());
        couponQuery.eq("status", 2);
        CouponReceiveLog usedCoupon = couponReceiveLogMapper.selectOne(couponQuery);

        if (usedCoupon != null) {
            // 更新优惠券领取记录状态
            CouponReceiveLog updateCouponReceiveLog = new CouponReceiveLog();
            updateCouponReceiveLog.setId(usedCoupon.getId());
            updateCouponReceiveLog.setOrderId(0);
            // 如果优惠券已过期，状态设为3（过期），否则设为1（可用）
            updateCouponReceiveLog.setStatus(LocalDateTime.now().isAfter(usedCoupon.getEndTime()) ? 3 : 1);
            updateCouponReceiveLog.setUpdateTime(LocalDateTime.now());
            couponReceiveLogMapper.updateById(updateCouponReceiveLog);

            // 减少对应优惠券的使用次数
            // 使用乐观锁更新优惠券使用次数
            QueryWrapper<Coupon> couponWrapper = new QueryWrapper<>();
            couponWrapper.eq("id", usedCoupon.getCouponId());
            Coupon coupon = couponMapper.selectOne(couponWrapper);
            
            if (coupon != null) {
                Coupon updateCoupon = new Coupon();
                updateCoupon.setId(coupon.getId());
                updateCoupon.setUsedNum(Math.max(0, coupon.getUsedNum() - 1));
                updateCoupon.setUpdateTime(LocalDateTime.now());
                couponMapper.updateById(updateCoupon);
            }
        }
    }

    /**
     * 拆单
     * @param orderInfo 订单信息
     * @param refundInfo 退款信息
     */
    private void splitOrder(Order orderInfo, OrderRefund refundInfo) {
        try {
            // 原订单所有的子订单数据
            QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
            detailQuery.eq("order_id", orderInfo.getId());
            List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

            // 设置父订单（原订单）pid 为 -1,则可个关闭
            Order updateOrder = new Order();
            updateOrder.setId(orderInfo.getId());
            updateOrder.setPid(-1);
            updateOrder.setRefundedPrice(refundInfo.getRefundPrice());
            updateOrder.setRefundedNum(refundInfo.getRefundNum());
            updateOrder.setRefundStatus(3);
            updateOrder.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(updateOrder);

            // 重新生成订单
            rebuildOrder(orderInfo, detailList, refundInfo);
        } catch (Exception e) {
            throw new BusinessException("拆单失败：" + e.getMessage());
        }
    }

    /**
     * 重新生成订单
     * @param orderInfo 订单信息
     * @param detailList 订单详情列表
     * @param refundInfo 退款信息
     */
    private void rebuildOrder(Order orderInfo, List<OrderDetail> detailList, OrderRefund refundInfo) {
        // 退款总件数
        Map<String, Object> applyRefundData = JSONUtil.parseObj(refundInfo.getApplyRefundData());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyRefundData.get("orderNumData");
        
        Map<Integer, Integer> detailId2Data = new HashMap<>();
        int totalRefundNum = 0;
        for (Map<String, Object> vo : orderNumData) {
            Integer num = (Integer) vo.get("num");
            totalRefundNum += num;
            detailId2Data.put((Integer) vo.get("orderDetailId"), num);
        }

        BigDecimal totalRefundOrderPrice = BigDecimal.ZERO; // 累计订单金额
        BigDecimal totalRefundVipDiscount = BigDecimal.ZERO; // 累计会员打折金额
        BigDecimal totalRefundCouponAmount = BigDecimal.ZERO; // 累计优惠券优惠金额
        List<OrderDetail> newOrderDetail = new ArrayList<>(); // 新订单详情
        List<OrderDetail> refundOrderDetail = new ArrayList<>(); // 退款订单详情
        
        for (OrderDetail vo : detailList) {
            Integer id = vo.getId();
            if (detailId2Data.containsKey(id)) {
                Integer refundNum = detailId2Data.get(id);
                totalRefundOrderPrice = totalRefundOrderPrice.add(vo.getPrice().multiply(new BigDecimal(refundNum)));

                // 全退了
                if (vo.getCartNum().equals(refundNum)) {
                    OrderDetail refundDetail = new OrderDetail();
                    BeanUtils.copyProperties(vo, refundDetail);
                    refundDetail.setId(null);
                    refundOrderDetail.add(refundDetail);
                    totalRefundVipDiscount = totalRefundVipDiscount.add(vo.getVipDiscount());
                    totalRefundCouponAmount = totalRefundCouponAmount.add(vo.getCouponAmount());
                } else { // 若未全退
                    BigDecimal percent = new BigDecimal(vo.getCartNum() - refundNum).divide(new BigDecimal(vo.getCartNum()), 8, RoundingMode.HALF_UP);
                    BigDecimal refundVipDiscount = vo.getVipDiscount().multiply(new BigDecimal(1).subtract(percent)).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal refundCouponAmount = vo.getCouponAmount().multiply(new BigDecimal(1).subtract(percent)).setScale(2, RoundingMode.HALF_UP);

                    totalRefundVipDiscount = totalRefundVipDiscount.add(refundVipDiscount);
                    totalRefundCouponAmount = totalRefundCouponAmount.add(refundCouponAmount);

                    // 退款订单详情
                    OrderDetail refundDetail = new OrderDetail();
                    BeanUtils.copyProperties(vo, refundDetail);
                    refundDetail.setId(null);
                    refundDetail.setCartNum(refundNum);
                    refundDetail.setCouponAmount(refundCouponAmount);
                    refundDetail.setVipDiscount(refundVipDiscount);
                    refundDetail.setRefundedFlag(2);
                    refundDetail.setRefundedPrice(vo.getPrice().multiply(new BigDecimal(refundNum)).subtract(refundCouponAmount).subtract(refundVipDiscount));
                    refundDetail.setRefundedNum(new BigDecimal(refundNum));
                    refundOrderDetail.add(refundDetail);

                    // 剩下的订单详情
                    OrderDetail newDetail = new OrderDetail();
                    BeanUtils.copyProperties(vo, newDetail);
                    newDetail.setId(null);
                    newDetail.setCartNum(vo.getCartNum() - refundNum);
                    newDetail.setCouponAmount(vo.getCouponAmount().subtract(refundCouponAmount));
                    newDetail.setVipDiscount(vo.getVipDiscount().subtract(refundVipDiscount));
                    newDetail.setRefundedFlag(1);
                    newDetail.setRefundedPrice(BigDecimal.ZERO);
                    newDetail.setRefundedNum(BigDecimal.ZERO);
                    newOrderDetail.add(newDetail);
                }
            } else {
                OrderDetail newDetail = new OrderDetail();
                BeanUtils.copyProperties(vo, newDetail);
                newDetail.setId(null);
                newOrderDetail.add(newDetail);
            }
        }

        // 累计支付金额
        BigDecimal totalRefundPayPrice = totalRefundOrderPrice.subtract(totalRefundVipDiscount).subtract(totalRefundCouponAmount);

        // 记录两笔订单
        // 退款订单
        Order refundSubOrder = new Order();
        BeanUtils.copyProperties(orderInfo, refundSubOrder);
        refundSubOrder.setId(null);
        refundSubOrder.setPid(orderInfo.getId());
        refundSubOrder.setOrderNo(ToolUtils.generateOrderNo("D"));
        refundSubOrder.setTotalNum(totalRefundNum);
        refundSubOrder.setOrderPrice(totalRefundOrderPrice);
        refundSubOrder.setPayPrice(totalRefundPayPrice);
        refundSubOrder.setVipDiscount(totalRefundVipDiscount);
        refundSubOrder.setCouponAmount(totalRefundCouponAmount);
        refundSubOrder.setPostage(BigDecimal.ZERO); // 不全退，不退邮费
        refundSubOrder.setPayPostage(BigDecimal.ZERO);
        refundSubOrder.setRefundStatus(3);
        refundSubOrder.setPayStatus(3);
        refundSubOrder.setStatus(8);
        refundSubOrder.setRefundedPrice(totalRefundPayPrice);
        refundSubOrder.setRefundedNum(totalRefundNum);
        refundSubOrder.setCreateTime(LocalDateTime.now());
        refundSubOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(refundSubOrder);

        if (!refundOrderDetail.isEmpty()) {
            for (OrderDetail vo : refundOrderDetail) {
                vo.setOrderId(refundSubOrder.getId());
            }
            // 批量插入退款订单详情
            for (OrderDetail detail : refundOrderDetail) {
                orderDetailMapper.insert(detail);
            }
        }

        // 新订单
        Order newSubOrder = new Order();
        BeanUtils.copyProperties(orderInfo, newSubOrder);
        newSubOrder.setId(null);
        newSubOrder.setPid(orderInfo.getId());
        newSubOrder.setOrderNo(ToolUtils.generateOrderNo("D"));
        newSubOrder.setTotalNum(orderInfo.getTotalNum() - totalRefundNum);
        newSubOrder.setOrderPrice(orderInfo.getOrderPrice().subtract(totalRefundOrderPrice));
        newSubOrder.setPayPrice(orderInfo.getPayPrice().subtract(totalRefundPayPrice));
        newSubOrder.setVipDiscount(orderInfo.getVipDiscount().subtract(totalRefundVipDiscount));
        newSubOrder.setCouponAmount(orderInfo.getCouponAmount().subtract(totalRefundCouponAmount));
        newSubOrder.setRefundStatus(1);
        newSubOrder.setCreateTime(LocalDateTime.now());
        newSubOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(newSubOrder);

        if (!newOrderDetail.isEmpty()) {
            for (OrderDetail vo : newOrderDetail) {
                vo.setOrderId(newSubOrder.getId());
            }
            // 批量插入新订单详情
            for (OrderDetail detail : newOrderDetail) {
                orderDetailMapper.insert(detail);
            }
        }

        QueryWrapper<OrderAddress> addressQuery = new QueryWrapper<>();
        addressQuery.eq("order_id", orderInfo.getId());
        OrderAddress orderAddressInfo = orderAddressMapper.selectOne(addressQuery);
        
        // 重新绑定收货地址
        if (orderAddressInfo != null) {
            OrderAddress updateAddress = new OrderAddress();
            updateAddress.setId(orderAddressInfo.getId());
            updateAddress.setOrderId(newSubOrder.getId());
            orderAddressMapper.updateById(updateAddress);

            // 为退款订单创建地址记录
            OrderAddress refundAddress = new OrderAddress();
            BeanUtils.copyProperties(orderAddressInfo, refundAddress);
            refundAddress.setId(null);
            refundAddress.setOrderId(refundSubOrder.getId());
            orderAddressMapper.insert(refundAddress);
        }

        // 将退款申请，绑定到已经退款的订单上
        OrderRefund updateRefund = new OrderRefund();
        updateRefund.setId(refundInfo.getId());
        updateRefund.setOrderId(refundSubOrder.getId());
        orderRefundMapper.updateById(updateRefund);
    }

    /**
     * 重新计算会员等级
     * @param orderParam 订单参数
     * @param experience 经验值
     */
    private void calcUserVip(Order orderParam, Integer experience) {
        // 记录变更日志
        UserExperienceLog userExperienceLog = new UserExperienceLog();
        userExperienceLog.setUserId(orderParam.getUserId());
        userExperienceLog.setExperience(-experience);
        userExperienceLog.setOrderId(orderParam.getId());
        userExperienceLog.setOrderCode(orderParam.getOrderNo());
        userExperienceLog.setRemark("退款收回");
        userExperienceLog.setCreateTime(LocalDateTime.now());
        userExperienceLogMapper.insert(userExperienceLog);

        // 等级梯度
        QueryWrapper<UserLevel> levelQuery = new QueryWrapper<>();
        levelQuery.select("level", "experience");
        levelQuery.orderByAsc("level");
        List<UserLevel> userLevelList = userLevelMapper.selectList(levelQuery);

        // 用户基础信息
        QueryWrapper<User> userQuery = new QueryWrapper<>();
        userQuery.select("experience", "vip_level");
        userQuery.eq("id", orderParam.getUserId());
        User userInfo = userMapper.selectOne(userQuery);

        if (userInfo != null) {
            // 计算此次后的等级
            int nowExperience = userInfo.getExperience() - experience;
            nowExperience = Math.max(0, nowExperience);
            int level = 0;
            
            for (UserLevel vo : userLevelList) {
                if (nowExperience > vo.getExperience()) {
                    level = vo.getLevel();
                }
            }

            User updateUser = new User();
            updateUser.setId(orderParam.getUserId());
            
            if (level < userInfo.getVipLevel()) { // 如果等级下降
                updateUser.setExperience(nowExperience);
                updateUser.setVipLevel(level);
            } else {
                updateUser.setExperience(nowExperience);
            }

            userMapper.updateById(updateUser);
        }
    }

    /**
     * 退还库存
     * @param refundInfo 退款信息
     * @param orderInfo 订单信息
     */
    private void giveBackSaleAndStore(OrderRefund refundInfo, Order orderInfo) {
        try {
            // 普通订单
            if (orderInfo.getType() == 1) {
                giveBackNormalOrderStock(refundInfo, orderInfo);
            } else if (orderInfo.getType() == 2) { // 拼团订单
                // TODO: 实现拼团订单库存退还
            } else if (orderInfo.getType() == 3) { // 秒杀订单
                giveBackSeckillOrderStock(refundInfo, orderInfo);
            } else if (orderInfo.getType() == 4) { // 砍价订单
                // TODO: 实现砍价订单库存退还
            }
        } catch (Exception e) {
            log.error("退还库存失败", e);
            throw new BusinessException("退还库存失败：" + e.getMessage());
        }
    }

    /**
     * 退还普通订单库存
     * @param refundInfo 退款信息
     * @param orderInfo 订单信息
     */
    private void giveBackNormalOrderStock(OrderRefund refundInfo, Order orderInfo) {
        // 解析申请退款数据
        Map<String, Object> applyRefundData = JSONUtil.parseObj(refundInfo.getApplyRefundData());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyRefundData.get("orderNumData");
        
        Map<Integer, Integer> detailId2Num = new HashMap<>();
        for (Map<String, Object> vo : orderNumData) {
            detailId2Num.put((Integer) vo.get("orderDetailId"), (Integer) vo.get("num"));
        }

        // 查询订单详情
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.in("id", detailId2Num.keySet());
        List<OrderDetail> orderDetailList = orderDetailMapper.selectList(detailQuery);

        for (OrderDetail orderDetail : orderDetailList) {
            Integer refundNum = detailId2Num.get(orderDetail.getId());
            
            // 如果有规格ID，更新规格商品库存和销量
            if (orderDetail.getRuleId() != null && orderDetail.getRuleId() > 0) {
                // 查询规格商品信息
                GoodsRuleExtend goodsRuleExtend = goodsRuleExtendMapper.selectById(orderDetail.getRuleId());
                if (goodsRuleExtend != null) {
                    // 更新规格商品库存和销量
                    GoodsRuleExtend updateRuleExtend = new GoodsRuleExtend();
                    updateRuleExtend.setId(orderDetail.getRuleId());
                    updateRuleExtend.setStock(goodsRuleExtend.getStock() + refundNum);
                    updateRuleExtend.setSales(Math.max(0, goodsRuleExtend.getSales() - refundNum));
                    goodsRuleExtendMapper.updateById(updateRuleExtend);
                }
            }
            
            // 更新商品库存和销量
            Goods goods = goodsMapper.selectById(orderDetail.getGoodsId());
            if (goods != null) {
                Goods updateGoods = new Goods();
                updateGoods.setId(orderDetail.getGoodsId());
                updateGoods.setStock(goods.getStock() + refundNum);
                updateGoods.setSales(Math.max(0, goods.getSales() - refundNum));
                updateGoods.setUpdateTime(LocalDateTime.now());
                goodsMapper.updateById(updateGoods);
            }
        }
    }

    /**
     * 退还秒杀订单库存
     * @param refundInfo 退款信息
     * @param orderInfo 订单信息
     */
    private void giveBackSeckillOrderStock(OrderRefund refundInfo, Order orderInfo) {
        // 解析申请退款数据
        Map<String, Object> applyRefundData = JSONUtil.parseObj(refundInfo.getApplyRefundData());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyRefundData.get("orderNumData");
        
        Map<Integer, Integer> detailId2Num = new HashMap<>();
        for (Map<String, Object> vo : orderNumData) {
            detailId2Num.put((Integer) vo.get("orderDetailId"), (Integer) vo.get("num"));
        }

        // 查询订单详情
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", orderInfo.getId());
        OrderDetail orderDetail = orderDetailMapper.selectOne(detailQuery);
        
        if (orderDetail == null) {
            return;
        }

        // 查询秒杀订单关联信息
        QueryWrapper<SeckillOrder> seckillOrderQuery = new QueryWrapper<>();
        seckillOrderQuery.eq("order_id", orderInfo.getId());
        SeckillOrder seckillOrder = seckillOrderMapper.selectOne(seckillOrderQuery);
        
        if (seckillOrder == null) {
            return;
        }

        Integer refundNum = detailId2Num.get(orderDetail.getId());
        if (refundNum == null) {
            refundNum = orderDetail.getCartNum();
        }

        // 查询秒杀活动商品信息
        QueryWrapper<SeckillActivityGoods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.eq("activity_id", seckillOrder.getSeckillId())
                .eq("sku", orderDetail.getRule());
        SeckillActivityGoods seckillActivityGoods = seckillActivityGoodsMapper.selectOne(goodsQueryWrapper);
        
        if (seckillActivityGoods != null) {
            // 更新秒杀活动商品库存和销量
            SeckillActivityGoods updateGoods = new SeckillActivityGoods();
            updateGoods.setId(seckillActivityGoods.getId());
            updateGoods.setStock(seckillActivityGoods.getStock() + refundNum);
            updateGoods.setSales(Math.max(0, seckillActivityGoods.getSales() - refundNum));
            updateGoods.setUpdateTime(LocalDateTime.now());
            seckillActivityGoodsMapper.updateById(updateGoods);
        }
        
        // 查询秒杀活动信息
        SeckillActivity seckillActivity = seckillActivityMapper.selectById(seckillOrder.getSeckillId());
        
        if (seckillActivity != null) {
            // 更新秒杀活动库存和销量
            SeckillActivity updateSeckill = new SeckillActivity();
            updateSeckill.setId(seckillActivity.getId());
            updateSeckill.setStock(seckillActivity.getStock() + refundNum);
            updateSeckill.setSales(Math.max(0, seckillActivity.getSales() - refundNum));
            updateSeckill.setTotalBuyNum(Math.max(0, seckillActivity.getTotalBuyNum() - refundNum));
            updateSeckill.setUpdateTime(LocalDateTime.now());
            seckillActivityMapper.updateById(updateSeckill);
        }

        // 更新Redis中的秒杀库存
        try {
            // 构建Redis key，需要根据商品规格类型确定key格式
            String seckillKey;
            
            // 使用之前已经查询的seckillActivity变量判断是单规格还是多规格
            if (seckillActivity != null) {
                // 单规格商品：seckill:活动ID
                // 多规格商品：seckill:活动ID:SKU
                if (seckillActivity.getGoodsRule() != null && seckillActivity.getGoodsRule() == 1) {
                    // 单规格商品
                    seckillKey = "seckill:" + seckillOrder.getSeckillId();
                } else {
                    // 多规格商品
                    seckillKey = "seckill:" + seckillOrder.getSeckillId() + ":" + orderDetail.getRule();
                }
                
                // 增加Redis中的库存
                redisTemplate.opsForValue().increment(seckillKey, refundNum);
                log.info("秒杀订单退款，已更新Redis库存，key: {}, 增加数量: {}", seckillKey, refundNum);
            }
        } catch (Exception e) {
            log.error("更新Redis秒杀库存失败", e);
            // Redis更新失败不影响主流程，只记录日志
        }
    }
}