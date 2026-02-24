// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.order;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.OrderConfigEnum;
import sparkshop.common.enums.OrderStatusEnum;
import sparkshop.common.enums.PayStatusEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.IpUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.order.*;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserExperienceLog;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.extend.express.IExpress;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.helper.PaymentUtils;
import sparkshop.service.extend.payment.PayByPlatform;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.intefaces.front.order.IUserOrderService;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.order.*;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserExperienceLogMapper;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.front.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.payment.PaymentCreateRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserOrderServiceImpl implements IUserOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private PaymentUtils paymentUtils;

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    @Autowired
    private PayByPlatform payByPlatform;

    @Autowired
    private OrderCommentMapper orderCommentMapper;

    @Autowired
    private UserExperienceLogMapper userExperienceLogMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private OrderExpressMapper orderExpressMapper;

    @Autowired
    private sparkshop.service.extend.express.ExpressProvider expressProvider;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     */
    @Override
    public UserSimpleDataVo getCurrentUserInfo() {
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("请登录");
        }
        return userInfo;
    }

    /**
     * 获取用户订单列表
     * @param param 请求参数
     * @return 订单列表
     */
    @Override
    public PageResult<UserOrderListResponseVo> getUserOrderList(UserOrderListRequestVo param) {

        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 构建查询条件
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userInfo.getId())
                .ge(Order::getPid, 0)
                .eq(Order::getIsDel, 1)
                .eq(Order::getUserDel, 1) // 用户未删除的订单
                .orderByDesc(Order::getId);

        // 小程序端 status = 0 表示待评价
        if (param.getStatus() == 0) {
            queryWrapper.eq(Order::getStatus, 6);
            queryWrapper.eq(Order::getUserComments, 1);
        } else if (param.getStatus() > 0) {
            queryWrapper.eq(Order::getStatus, param.getStatus());
        }

        // 关键词搜索
        if (StrUtil.isNotEmpty(param.getKeywords())) {
            queryWrapper.eq(Order::getOrderNo, param.getKeywords());
        }

        // 分页查询
        IPage<Order> page = new Page<>(param.getPage(), param.getLimit());
        IPage<Order> orderPage = orderMapper.selectPage(page, queryWrapper);

        // 收集订单ID和商品ID
        Map<Integer, Integer> goodsIdMap = new HashMap<>();
        
        // 转换为响应VO
        List<UserOrderListResponseVo> voList = new ArrayList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (Order order : orderPage.getRecords()) {
            UserOrderListResponseVo vo = convertToOrderListVo(order, storeDomain);
            
            // 设置状态文本和支付方式文本
            if (order.getRefundStatus() != null && order.getRefundStatus() > 1) {
                vo.setStatusTxt(OrderConfigEnum.getRefundStatusMsg(order.getRefundStatus()));
            } else {
                vo.setStatusTxt(OrderConfigEnum.getOrderStatusMsg(order.getStatus()));
            }
            vo.setPayTxt(OrderConfigEnum.getPayWayMsg(order.getPayWay()));

            // 查询退款信息
            QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
            refundQuery.eq("order_id", order.getId());
            refundQuery.orderByDesc("id");
            refundQuery.last("limit 1");
            OrderRefund orderRefund = orderRefundMapper.selectOne(refundQuery);
            vo.setRefund(orderRefund);
            
            // 处理退款申请数量
            Map<Integer, Integer> applyMap = new HashMap<>();
            if (orderRefund != null && StrUtil.isNotEmpty(orderRefund.getApplyRefundData())) {
                JSONObject jsonObject = JSONUtil.parseObj(orderRefund.getApplyRefundData());
                JSONArray applyData = jsonObject.getJSONArray("orderNumData");
                for (int i = 0; i < applyData.size(); i++) {
                    applyMap.put(applyData.getJSONObject(i).getInt("orderDetailId"), applyData.getJSONObject(i).getInt("num"));
                }
            }

            // 设置退款数量
            for (UserOrderListResponseVo.OrderDetailVo detail : vo.getOrderDetailList()) {
                goodsIdMap.put(order.getId(), detail.getGoodsId());
                
                // 设置申请退款数量
                if (applyMap.containsKey(detail.getId())) {
                    detail.setApplyRefundNum(applyMap.get(detail.getId()));
                }
            }
            
            voList.add(vo);
        }

        // 查询商品信息
        if (!goodsIdMap.isEmpty()) {
            QueryWrapper<Goods> goodsQuery = new QueryWrapper<>();
            // 对商品ID进行去重处理
            List<Integer> distinctGoodsIds = goodsIdMap.values().stream()
                    .distinct()
                    .collect(Collectors.toList());
            goodsQuery.in("id", distinctGoodsIds);
            goodsQuery.select("id", "type");
            List<Goods> goodsList = goodsMapper.selectList(goodsQuery);
            
            // 构建商品ID到类型的映射
            Map<Integer, Integer> goodsTypeMap = new HashMap<>();
            for (Goods goods : goodsList) {
                goodsTypeMap.put(goods.getId(), goods.getType());
            }
            
            // 设置商品类型
            for (UserOrderListResponseVo vo : voList) {

                if (goodsIdMap.containsKey(vo.getId())) {
                    vo.setGoodsType(goodsTypeMap.get(goodsIdMap.get(vo.getId())));
                }
            }
        }

        // 使用PageResult构建分页信息
        return PageResult.iPageHandle(
            orderPage.getTotal(),
            (long) param.getPage(),
            (long) param.getLimit(),
            voList
        );
    }

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单详情
     */
    @Override
    public UserOrderDetailResponseVo getOrderDetail(Integer orderId) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 查询订单信息
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.eq("id", orderId)
                .eq("user_id", userInfo.getId())
                .eq("user_del", 1);
        Order order = orderMapper.selectOne(orderQuery);

        if (order == null) {
            throw new BusinessException("订单信息不存在");
        }

        // 转换为详情VO
        return convertToOrderDetailVo(order, userInfo.getId());
    }

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean orderCancel(Integer orderId) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 查询订单信息
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userInfo.getId())) {
            throw new BusinessException("订单信息不存在");
        }

        // 检查订单状态是否可以取消
        if (order.getStatus() != 2) { // 只有待支付状态可以取消
            throw new BusinessException("当前订单状态不能取消");
        }

        // 更新订单状态
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setStatus(7); // 已取消
        updateOrder.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);

        // 记录状态变更
        OrderStatusChange statusChange = new OrderStatusChange();
        statusChange.setOrderId(orderId);
        statusChange.setOriginalStatus(2);
        statusChange.setNewStatus(7);
        statusChange.setMsg("用户取消订单");
        statusChange.setOperatorId(userInfo.getId());
        statusChange.setOperatorName(userInfo.getNickname());
        statusChange.setCreateTime(LocalDateTime.now());
        orderStatusChangeMapper.insert(statusChange);

        return true;
    }

    /**
     * 去支付
     * @param param 支付参数
     * @return 支付信息
     */
    @Override
    @Transactional
    public Object goPay(UserOrderGoPayRequestVo param) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 查询订单信息
        Order order = orderMapper.selectById(param.getOrderId());
        if (order == null || !order.getUserId().equals(userInfo.getId())) {
            throw new BusinessException("订单信息不存在");
        }

        // 检查订单状态
        if (order.getPayStatus() != 1) { // 只有待支付状态可以支付
            throw new BusinessException("当前订单状态不能支付");
        }

        // 查询用户信息
        User user = userMapper.selectById(userInfo.getId());
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }

        try {

            // 更新支付单号
            String payOrderNo = ToolUtils.generateOrderNo("P");
            order.setPayOrderNo(payOrderNo);
            orderMapper.updateById(order);

            Map<String, String> baseConfig = configHelper.get("base");
            // 如果需要支付，则根据目前的情况拉起三方
            IPaymentService payProvider = paymentServiceFactory.getPaymentService(paymentUtils.getPayTypeMap().get(param.getPayWay()));
            PaymentCreateRequest payParam = new PaymentCreateRequest();
            payParam.setOutTradeNo(payOrderNo);
            payParam.setTotalAmount(order.getPayPrice());
            payParam.setSubject("订单支付-" + order.getOrderNo());
            payParam.setOpenid(user.getOpenId());
            payParam.setNotifyUrl(paymentUtils.getNotifyUrlMap(baseConfig.get("website_url")).get(param.getPayWay()));
            payParam.setReturnUrl(baseConfig.get("h5_domain") + "/#/pages/order/order");
            payParam.setCertPath(uploadPath);

            String platform = StrUtil.isEmpty(IpUtils.getPlatform()) ? "pc" : IpUtils.getPlatform();

            Map<String, Object> orderParamData = new HashMap<>();
            orderParamData.put("orderParam", payByPlatform.doPay(payProvider, platform, payParam, param.getPayWay()));
            orderParamData.put("orderNo", order.getOrderNo());
            return orderParamData;
        } catch (Exception e) {
            log.error("支付失败: {}", e.getMessage());
            throw new BusinessException("支付失败: " + e.getMessage());
        }
    }

    /**
     * 确认收货
     * @param orderId 订单ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doReceived(Integer orderId) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 查询订单信息
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userInfo.getId())) {
            throw new BusinessException("订单信息不存在");
        }

        // 检查订单状态
        if (order.getStatus() != 4) { // 只有待收货状态可以确认收货
            throw new BusinessException("当前订单状态不能确认收货");
        }

        // 查询是否开启会员等级
        Integer experience = 0;
        Map<String, String> vipConfig = configHelper.get("shop_user_level");
        if (vipConfig != null && "1".equals(vipConfig.get("user_level_open"))) {
            experience = dealIncUserVip(order, vipConfig, userInfo.getId());
        }

        // 更新订单状态
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setStatus(6); // 交易完成
        updateOrder.setExperience(experience); // 设置经验值
        updateOrder.setReceivedTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);

        // 记录状态变更
        OrderStatusChange statusChange = new OrderStatusChange();
        statusChange.setOrderId(orderId);
        statusChange.setOriginalStatus(4);
        statusChange.setNewStatus(6);
        statusChange.setMsg("用户确认收货");
        statusChange.setOperatorId(userInfo.getId());
        statusChange.setOperatorName(userInfo.getNickname());
        statusChange.setCreateTime(LocalDateTime.now());
        orderStatusChangeMapper.insert(statusChange);
    }

    /**
     * 评价订单
     * @param param 评价参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doAppraise(UserOrderAppraiseRequestVo param) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();

        // 查询订单详情
        OrderDetail orderDetail = orderDetailMapper.selectById(param.getOrderDetailId());
        if (orderDetail == null) {
            throw new BusinessException("订单详情不存在");
        }

        // 查询订单信息
        Order order = orderMapper.selectById(orderDetail.getOrderId());
        if (order == null || !order.getUserId().equals(userInfo.getId())) {
            throw new BusinessException("订单信息不存在");
        }

        // 检查订单状态
        if (order.getStatus() != 6) { // 只有交易完成状态可以评价
            throw new BusinessException("当前订单状态不能评价");
        }

        // 检查是否已评价
        if (orderDetail.getUserComments() == 2) {
            throw new BusinessException("该商品已评价");
        }

        // 更新订单详情评价状态
        OrderDetail updateDetail = new OrderDetail();
        updateDetail.setId(param.getOrderDetailId());
        updateDetail.setUserComments(2); // 已评价
        updateDetail.setUserCommentsTime(LocalDateTime.now());
        orderDetailMapper.updateById(updateDetail);

        OrderComment orderComment = new OrderComment();
        orderComment.setOrderId(param.getOrderId());
        orderComment.setOrderDetailId(param.getOrderDetailId());
        orderComment.setGoodsId(orderDetail.getGoodsId());
        orderComment.setGoodsName(orderDetail.getGoodsName());
        orderComment.setType(param.getType());
        orderComment.setDescMatch(param.getDescMatch());
        orderComment.setSku(orderDetail.getRule());
        orderComment.setContent(param.getContent());
        orderComment.setPictures(param.getPictures());
        orderComment.setUserId(userInfo.getId());
        orderComment.setUserName(userInfo.getNickname());
        orderComment.setUserAvatar(userInfo.getAvatar());
        orderComment.setCreateTime(LocalDateTime.now());
        orderCommentMapper.insert(orderComment);

        // 检查订单下所有商品是否都已评价
        QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", order.getId())
                .eq("user_comments", 1); // 未评价
        Long count = orderDetailMapper.selectCount(queryWrapper);

        if (count == 0) {
            // 所有商品都已评价，更新订单状态
            Order updateOrder = new Order();
            updateOrder.setId(order.getId());
            updateOrder.setUserComments(2); // 已评价
            orderMapper.updateById(updateOrder);
        }
    }

    /**
     * 获取商品评论
     * @param orderId 订单ID
     * @param orderDetailId 订单详情ID
     * @return 评论信息
     */
    @Override
    public UserOrderAppraiseResponseVo getAppraise(Integer orderId, Integer orderDetailId) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        // 查询订单信息
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getId, orderId);
        queryWrapper.eq(Order::getUserId, userInfo.getId());
        queryWrapper.eq(Order::getStatus, 6);
        Order order = orderMapper.selectOne(queryWrapper);
        if (order == null) {
            throw new BusinessException("该订单不可评价");
        }

        // 查询订单详情
        OrderDetail orderDetail = orderDetailMapper.selectById(orderDetailId);
        if (orderDetail == null) {
            throw new BusinessException("订单详情不存在");
        }

        // 构建响应数据
        UserOrderAppraiseResponseVo responseVo = new UserOrderAppraiseResponseVo();
        responseVo.setOrderId(orderId);
        responseVo.setOrderDetailId(orderDetailId);
        responseVo.setGoodsId(orderDetail.getGoodsId());
        responseVo.setGoodsName(orderDetail.getGoodsName());

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        responseVo.setGoodsImage(imagesHelper.getGoodsLogoStr(orderDetail.getLogo(), storeDomain));

        responseVo.setRule(orderDetail.getRule());
        responseVo.setCartNum(orderDetail.getCartNum());
        responseVo.setPrice(orderDetail.getPrice());
        responseVo.setUserComments(orderDetail.getUserComments());
        
        // 这里简化处理，实际需要查询评价信息
        OrderComment commentInfo = orderCommentMapper.selectOne(new LambdaQueryWrapper<OrderComment>().eq(OrderComment::getOrderDetailId, orderDetailId));
        if (commentInfo != null) {
            UserOrderAppraiseResponseVo.GoodsCommentVo commentVo = new UserOrderAppraiseResponseVo.GoodsCommentVo();
            BeanUtils.copyProperties(commentInfo, commentVo);
            List<GoodsImageItemVo> imagesList = imagesHelper.getGoodsImageList(commentVo.getPictures(), storeDomain);
            commentVo.setPictures(String.join(",", imagesList.stream().map(GoodsImageItemVo::getPath).toList()));

            responseVo.setComment(commentVo);
        }

        return responseVo;
    }

    /**
     * 获取物流信息
     * @param orderId 订单ID
     * @return 物流信息
     */
    @Override
    public UserOrderExpressResponseVo getExpressInfo(Integer orderId) {
        // 获取当前用户信息
        UserSimpleDataVo userInfo = getCurrentUserInfo();
        
        // 查询订单信息
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userInfo.getId())) {
            throw new BusinessException("订单信息不存在");
        }

        // 检查订单状态
        if (order.getStatus() < 3) { // 只有已发货状态才能查看物流
            throw new BusinessException("当前订单状态不能查看物流");
        }

        // 查询订单地址信息
        QueryWrapper<OrderAddress> addressQuery = new QueryWrapper<>();
        addressQuery.eq("order_id", orderId);
        OrderAddress orderAddress = orderAddressMapper.selectOne(addressQuery);
        if (orderAddress == null) {
            throw new BusinessException("订单地址信息不存在");
        }

        // 查询物流信息
        QueryWrapper<OrderExpress> expressQuery = new QueryWrapper<>();
        expressQuery.eq("order_id", orderId);
        expressQuery.eq("type", 1); // 发货物流
        OrderExpress orderExpress = orderExpressMapper.selectOne(expressQuery);

        // 无发货信息
        if (orderExpress == null) {
            UserOrderExpressResponseVo responseVo = new UserOrderExpressResponseVo();
            responseVo.setDeliveryName(order.getDeliveryName());
            responseVo.setDeliveryCode(order.getDeliveryCode());
            responseVo.setDeliveryNo(order.getDeliveryNo());
            responseVo.setDeliveryTime(order.getDeliveryTime());
            responseVo.setTraceList(new ArrayList<>());
            return responseVo;
        }

        // 构建响应数据
        UserOrderExpressResponseVo responseVo = new UserOrderExpressResponseVo();
        responseVo.setDeliveryName(order.getDeliveryName());
        responseVo.setDeliveryCode(order.getDeliveryCode());
        responseVo.setDeliveryNo(order.getDeliveryNo());
        responseVo.setDeliveryTime(order.getDeliveryTime());

        // 设置收货地址
        String addressStr = orderAddress.getProvince() + orderAddress.getCity() + orderAddress.getCounty() + orderAddress.getDetail();
        responseVo.setAddress(addressStr);

        // 处理物流轨迹信息
        List<UserOrderExpressResponseVo.ExpressTraceVo> traceList = new ArrayList<>();
        JSONObject expressData = null;
        
        // 若查询结束了
        if (orderExpress.getEndFlag() == 1) {
            // 直接使用已存储的物流信息
            if (StrUtil.isNotEmpty(orderExpress.getExpress())) {
                expressData = JSONUtil.parseObj(orderExpress.getExpress());
                traceList = parseExpressData(orderExpress.getExpress());
            }
        } else {
            // 需要查询最新物流信息
            if (StrUtil.isNotEmpty(orderExpress.getExpress())) {
                // 2小时查一次
                if (orderExpress.getUpdateTime() != null &&
                    java.time.Duration.between(orderExpress.getUpdateTime(), java.time.LocalDateTime.now()).toHours() > 2) {
                     
                    String latestExpressData = queryLatestExpressData(orderExpress, order, orderAddress);
                    if (StrUtil.isNotEmpty(latestExpressData)) {
                        expressData = JSONUtil.parseObj(latestExpressData);
                        traceList = parseExpressData(latestExpressData);
                    }
                } else {
                    // 使用已存储的物流信息
                    expressData = JSONUtil.parseObj(orderExpress.getExpress());
                    traceList = parseExpressData(orderExpress.getExpress());
                }
            } else {
                // 首次查询
                String latestExpressData = queryLatestExpressData(orderExpress, order, orderAddress);
                if (StrUtil.isNotEmpty(latestExpressData)) {
                    expressData = JSONUtil.parseObj(latestExpressData);
                    traceList = parseExpressData(latestExpressData);
                }
            }
        }

        // 设置物流详细信息
        if (expressData != null) {
            // 检查状态
            if (expressData.getInt("status") == 0 && expressData.containsKey("result")) {
                JSONObject result = expressData.getJSONObject("result");
                
                // 设置物流详细信息
                responseVo.setIssign(result.getStr("issign"));
                responseVo.setExpName(result.getStr("expName"));
                responseVo.setExpSite(result.getStr("expSite"));
                responseVo.setExpPhone(result.getStr("expPhone"));
                responseVo.setLogo(result.getStr("logo"));
                responseVo.setCourier(result.getStr("courier"));
                responseVo.setCourierPhone(result.getStr("courierPhone"));
                responseVo.setUpdateTime(result.getStr("updateTime"));
                responseVo.setTakeTime(result.getStr("takeTime"));
                responseVo.setDeliverystatus(result.getStr("deliverystatus"));
            }
        }

        responseVo.setTraceList(traceList);
        return responseVo;
    }

    /**
     * 查询最新物流信息
     * @param orderExpress 订单物流信息
     * @param order 订单信息
     * @param orderAddress 订单地址信息
     * @return 物流轨迹列表
     */
    private List<UserOrderExpressResponseVo.ExpressTraceVo> queryLatestExpress(
            OrderExpress orderExpress, Order order, OrderAddress orderAddress) {
        
        String expressData = queryLatestExpressData(orderExpress, order, orderAddress);
        if (StrUtil.isNotEmpty(expressData)) {
            return parseExpressData(expressData);
        }
        return new ArrayList<>();
    }

    /**
     * 查询最新物流信息数据
     * @param orderExpress 订单物流信息
     * @param order 订单信息
     * @param orderAddress 订单地址信息
     * @return 物流信息JSON字符串
     */
    private String queryLatestExpressData(
            OrderExpress orderExpress, Order order, OrderAddress orderAddress) {
        
        // 构建查询参数
        Map<String, Object> param = new HashMap<>();
        param.put("id", orderExpress.getId());
        param.put("order_id", order.getId());
        // 快递单号:手机号后4位
        String phoneNo = order.getDeliveryNo() + ":" + orderAddress.getPhone().substring(Math.max(0, orderAddress.getPhone().length() - 4));
        param.put("no", phoneNo);
        param.put("type", order.getDeliveryCode());

        // 调用物流策略查询
        IExpress expressService = expressProvider.getExpress("aliyun");
        IExpress.ExpressResult result = expressService.search(param);

        // 更新物流信息
        if (result.getSuccess() && StrUtil.isNotEmpty(result.getData())) {
            // 判断是否结束
            Integer endFlag = 2;
            if (result.getDeliveryStatus() != null && result.getDeliveryStatus() >= 3) {
                endFlag = 1;
            }

            // 更新物流信息到数据库
            OrderExpress updateExpress = new OrderExpress();
            updateExpress.setId(orderExpress.getId());
            updateExpress.setEndFlag(endFlag);
            updateExpress.setExpress(result.getData());
            updateExpress.setUpdateTime(LocalDateTime.now());
            orderExpressMapper.updateById(updateExpress);

            return result.getData();
        }

        return null;
    }

    /**
     * 解析物流数据
     * @param expressData 物流数据JSON字符串
     * @return 物流轨迹列表
     */
    private List<UserOrderExpressResponseVo.ExpressTraceVo> parseExpressData(String expressData) {
        List<UserOrderExpressResponseVo.ExpressTraceVo> traceList = new ArrayList<>();
        
        try {
            JSONObject jsonObject = JSONUtil.parseObj(expressData);
            
            // 检查状态
            if (jsonObject.getInt("status") == 0 && jsonObject.containsKey("result")) {
                JSONObject result = jsonObject.getJSONObject("result");
                if (result.containsKey("list")) {
                    Object listObj = result.get("list");
                    if (listObj instanceof JSONArray listArray) {
                        for (int i = 0; i < listArray.size(); i++) {
                            JSONObject item = listArray.getJSONObject(i);
                            UserOrderExpressResponseVo.ExpressTraceVo traceVo = new UserOrderExpressResponseVo.ExpressTraceVo();
                            
                            // 解析时间
                            if (item.containsKey("time")) {
                                try {
                                    String timeStr = item.getStr("time");
                                    // 简单处理时间格式，实际可能需要更复杂的解析
                                    traceVo.setTime(java.time.LocalDateTime.parse(timeStr.replace(" ", "T")));
                                } catch (Exception e) {
                                    traceVo.setTime(java.time.LocalDateTime.now());
                                }
                            }
                            
                            // 解析描述 - 注意PHP版本中使用的是"status"字段作为描述
                            if (item.containsKey("status")) {
                                traceVo.setDesc(item.getStr("status"));
                            }
                            
                            // 解析状态
                            traceVo.setStatus(item.getStr("status"));
                            
                            traceList.add(traceVo);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析物流数据失败: {}", e.getMessage());
        }
        
        return traceList;
    }

    /**
     * 转换为订单列表VO
     */
    private UserOrderListResponseVo convertToOrderListVo(Order order, Map<String, String> storeDomain) {
        UserOrderListResponseVo vo = new UserOrderListResponseVo();
        BeanUtils.copyProperties(order, vo);

        // 查询订单商品
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", order.getId());
        List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

        List<UserOrderListResponseVo.OrderDetailVo> detailVoList = new ArrayList<>();
        for (OrderDetail detail : detailList) {
            UserOrderListResponseVo.OrderDetailVo detailVo = new UserOrderListResponseVo.OrderDetailVo();
            BeanUtils.copyProperties(detail, detailVo);

            detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
            detailVoList.add(detailVo);
        }
        vo.setOrderDetailList(detailVoList);

        return vo;
    }

    /**
     * 转换为订单详情VO
     */
    private UserOrderDetailResponseVo convertToOrderDetailVo(Order order, Integer userId) {
        UserOrderDetailResponseVo vo = new UserOrderDetailResponseVo();
        BeanUtils.copyProperties(order, vo);

        // 是否可以退款
        if (order.getStatus().equals(6)) {
            // 状态为7时，检查收货时间是否超过7天
            if (order.getReceivedTime() != null) {
                // 计算收货时间与当前时间的差值（天数）
                long daysBetween = java.time.Duration.between(order.getReceivedTime(), java.time.LocalDateTime.now()).toDays();
                // 如果超过7天，设置showCancel为false，否则为true
                vo.setShowCancel(daysBetween <= 7);
            } else {
                // 如果没有收货时间，默认可以取消
                vo.setShowCancel(true);
            }
        } else {
            // 其他状态默认可取消
            vo.setShowCancel(true);
        }
        vo.setPayStatusTxt(PayStatusEnum.getMsgByCode(vo.getPayStatus()));
        vo.setStatusTxt(OrderStatusEnum.getMsgByCode(vo.getStatus()));

        // 查询订单商品
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", order.getId());
        List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

        List<UserOrderDetailResponseVo.OrderDetailVo> detailVoList = new ArrayList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (OrderDetail detail : detailList) {
            UserOrderDetailResponseVo.OrderDetailVo detailVo = new UserOrderDetailResponseVo.OrderDetailVo();
            BeanUtils.copyProperties(detail, detailVo);
            detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
            detailVoList.add(detailVo);
        }
        vo.setDetail(detailVoList);

        QueryWrapper<OrderAddress> addressQuery = new QueryWrapper<>();
        addressQuery.eq("order_id", order.getId());
        OrderAddress orderAddress = orderAddressMapper.selectOne(addressQuery);

        if (orderAddress != null) {
            UserOrderDetailResponseVo.OrderAddressVo addressVo = new UserOrderDetailResponseVo.OrderAddressVo();
            BeanUtils.copyProperties(orderAddress, addressVo);
            vo.setAddress(addressVo);
        }

        return vo;
    }

    /**
     * 处理用户VIP等级
     * @param order 订单信息
     * @param vipConfig 会员等级配置
     * @param userId 用户ID
     * @return 经验值
     */
    private Integer dealIncUserVip(Order order, Map<String, String> vipConfig, Integer userId) {
        // 计算经验值
        BigDecimal givePoints = new BigDecimal(vipConfig.getOrDefault("give_points", "0"));
        BigDecimal experienceDecimal = order.getPayPrice().multiply(givePoints);
        Integer experience = experienceDecimal.setScale(0, RoundingMode.CEILING).intValue();

        // 记录经验值变动日志
        UserExperienceLog experienceLog = new UserExperienceLog();
        experienceLog.setUserId(userId);
        experienceLog.setExperience(experience);
        experienceLog.setOrderId(order.getId());
        experienceLog.setOrderCode(order.getOrderNo());
        experienceLog.setRemark("购物赠送");
        experienceLog.setCreateTime(LocalDateTime.now());
        userExperienceLogMapper.insert(experienceLog);

        // 查询用户当前信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            return experience;
        }

        // 查询所有等级梯度
        List<UserLevel> userLevelList = userLevelMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserLevel>()
                .select("level", "experience")
                .orderByAsc("level")
        );

        // 计算此次后的等级
        Integer nowExperience = (user.getExperience() != null ? user.getExperience() : 0) + experience;
        Integer level = 0;
        for (UserLevel userLevel : userLevelList) {
            if (nowExperience > userLevel.getExperience()) {
                level = userLevel.getLevel();
            }
        }

        // 更新用户经验值和等级
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setExperience(nowExperience);
        if (level > (user.getVipLevel() != null ? user.getVipLevel() : 0)) { // 如果等级增长
            updateUser.setVipLevel(level);
        }
        userMapper.updateById(updateUser);

        return nowExperience;
    }
}