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
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.OrderConfigEnum;
import sparkshop.common.enums.OrderStatusEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.order.*;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.order.IOrderRefundService;
import sparkshop.service.mapper.order.*;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.front.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderRefundServiceImpl implements IOrderRefundService {

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private sparkshop.service.helper.FrontUserHelper frontUserHelper;

    /**
     * 获取退款列表
     * @param param 请求参数
     * @return 退款列表
     */
    @Override
    public PageResult<OrderRefundListResponseVo> getRefundList(OrderRefundListRequestVo param) {
        // 获取当前用户信息
        var userInfo = frontUserHelper.getUserInfo();
        
        // 构建查询条件
        LambdaQueryWrapper<OrderRefund> queryWrapper = new LambdaQueryWrapper<OrderRefund>()
                .eq(OrderRefund::getUserId, userInfo.getId())
                .orderByDesc(OrderRefund::getId);

        if (param.getStatus() != null && param.getStatus() != 0) {
            queryWrapper.eq(OrderRefund::getStatus, param.getStatus());
        }

        // 分页查询
        IPage<OrderRefund> page = new Page<>(param.getPage(), param.getLimit());
        IPage<OrderRefund> refundPage = orderRefundMapper.selectPage(page, queryWrapper);

        // 转换为响应VO
        List<OrderRefundListResponseVo> voList = new ArrayList<>();
        for (OrderRefund refund : refundPage.getRecords()) {
            OrderRefundListResponseVo vo = new OrderRefundListResponseVo();
            BeanUtils.copyProperties(refund, vo);

            // 设置状态文本
            if (refund.getRefundType() == 2 && refund.getStep() == 3) {
                vo.setStatusTxt("待退货");
            } else {
                vo.setStatusTxt(OrderConfigEnum.getRefundOrderStatusMsg(refund.getStatus()));
            }

            // 解析退款商品数据
            if (StrUtil.isNotEmpty(refund.getApplyRefundData())) {
                Map<String, Object> applyData = JSONUtil.parseObj(refund.getApplyRefundData());
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyData.get("orderNumData");
                
                List<Integer> detailIds = orderNumData.stream()
                        .map(data -> (Integer) data.get("orderDetailId"))
                        .collect(Collectors.toList());

                // 查询订单详情
                QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
                detailQuery.in("id", detailIds);
                List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

                // 构建退款数量映射
                Map<Integer, Integer> numMap = new HashMap<>();
                for (Map<String, Object> data : orderNumData) {
                    numMap.put((Integer) data.get("orderDetailId"), (Integer) data.get("num"));
                }

                // 转换为VO
                List<OrderRefundListResponseVo.OrderDetailVo> goodsList = new ArrayList<>();
                Map<String, String> storeDomain = configHelper.getStoreUrlMap();
                for (OrderDetail detail : detailList) {
                    OrderRefundListResponseVo.OrderDetailVo detailVo = new OrderRefundListResponseVo.OrderDetailVo();
                    BeanUtils.copyProperties(detail, detailVo);
                    detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
                    detailVo.setApplyRefundNum(numMap.get(detail.getId()));
                    goodsList.add(detailVo);
                }
                vo.setGoodsList(goodsList);
            }

            voList.add(vo);
        }

        // 使用PageResult构建分页信息
        return PageResult.iPageHandle(
            refundPage.getTotal(),
            (long) param.getPage(),
            (long) param.getLimit(),
            voList
        );
    }

    /**
     * 获取退款详情
     * @param refundId 退款ID
     * @return 退款详情
     */
    @Override
    public OrderRefundDetailResponseVo getRefundDetail(Integer refundId) {
        // 获取当前用户信息
        var userInfo = frontUserHelper.getUserInfo();
        
        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", refundId).eq("user_id", userInfo.getId());
        OrderRefund refund = orderRefundMapper.selectOne(refundQuery);
        
        if (refund == null) {
            throw new BusinessException("退款信息不存在");
        }

        OrderRefundDetailResponseVo vo = new OrderRefundDetailResponseVo();
        BeanUtils.copyProperties(refund, vo);

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        if (!StringUtils.isEmpty(vo.getRefundImg())) {
            List<GoodsImageItemVo> imagesList = imagesHelper.getGoodsImageList(refund.getRefundImg(), storeDomain);
            vo.setRefundImg(imagesList.stream().map(GoodsImageItemVo::getPath).collect(Collectors.joining(",")));
        }

        // 查询订单信息
        Order order = orderMapper.selectById(refund.getOrderId());
        if (order != null) {
            OrderRefundDetailResponseVo.OrderInfoVo orderInfoVo = new OrderRefundDetailResponseVo.OrderInfoVo();
            BeanUtils.copyProperties(order, orderInfoVo);
            
            // 设置支付状态和支付方式文本
            orderInfoVo.setPayStatus(OrderConfigEnum.getPayStatusMsg(order.getPayStatus()));
            orderInfoVo.setPayWay(OrderConfigEnum.getPayWayMsg(order.getPayWay()));
            
            // 查询订单地址（仅实体商品）
            if (order.getType() == 1) {
                QueryWrapper<OrderAddress> addressQuery = new QueryWrapper<>();
                addressQuery.eq("order_id", order.getId());
                OrderAddress orderAddress = orderAddressMapper.selectOne(addressQuery);
                
                if (orderAddress != null) {
                    OrderRefundDetailResponseVo.OrderAddressVo addressVo = new OrderRefundDetailResponseVo.OrderAddressVo();
                    BeanUtils.copyProperties(orderAddress, addressVo);
                    orderInfoVo.setAddress(addressVo);
                }
            }

            vo.setOrderInfo(orderInfoVo);
        }

        // 解析退款商品数据
        if (StrUtil.isNotEmpty(refund.getApplyRefundData())) {
            Map<String, Object> applyData = JSONUtil.parseObj(refund.getApplyRefundData());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderNumData = (List<Map<String, Object>>) applyData.get("orderNumData");
            
            List<Integer> detailIds = orderNumData.stream()
                    .map(data -> (Integer) data.get("orderDetailId"))
                    .collect(Collectors.toList());

            // 查询订单详情
            QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
            detailQuery.in("id", detailIds);
            List<OrderDetail> detailList = orderDetailMapper.selectList(detailQuery);

            // 构建退款数量映射
            Map<Integer, Integer> numMap = new HashMap<>();
            for (Map<String, Object> data : orderNumData) {
                numMap.put((Integer) data.get("orderDetailId"), (Integer) data.get("num"));
            }

            // 转换为VO并计算总金额
            List<OrderRefundDetailResponseVo.OrderDetailVo> orderDetail = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            for (OrderDetail detail : detailList) {
                OrderRefundDetailResponseVo.OrderDetailVo detailVo = new OrderRefundDetailResponseVo.OrderDetailVo();
                BeanUtils.copyProperties(detail, detailVo);
                detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
                detailVo.setApplyRefundNum(numMap.get(detail.getId()));
                
                // 计算退款金额
                BigDecimal refundAmount = detail.getPrice().multiply(new BigDecimal(numMap.get(detail.getId())));
                totalAmount = totalAmount.add(refundAmount);
                
                orderDetail.add(detailVo);
            }
            
            vo.setOrderDetail(orderDetail);
            vo.setOrderPrice(totalAmount.setScale(2, RoundingMode.HALF_UP));
        }

        // 获取退货地址配置
        Map<String, String> refundAddress = configHelper.get("shop_refund");
        vo.setRefundAddress(refundAddress);

        return vo;
    }

    /**
     * 退款试算
     * @param param 请求参数
     * @return 试算结果
     */
    @Override
    public OrderRefundTrailResponseVo refundTrail(OrderRefundTrailRequestVo param) {
        // 构建退款数量映射
        Map<Integer, Integer> orderNumMap = new HashMap<>();
        if (param.getOrderNumData() != null) {
            for (OrderRefundTrailRequestVo.OrderNumData data : param.getOrderNumData()) {
                orderNumMap.put(data.getOrderDetailId(), data.getNum());
            }
        }

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();

        // 查询订单信息
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.eq("id", param.getOrderId())
                .in("status", 3, 4, 5, 6)
                .eq("user_id", userInfo.getId());
        Order order = orderMapper.selectOne(orderQuery);

        if (order == null) {
            throw new BusinessException("该订单状态已变更，请稍后再试");
        }

        if (order.getRefundStatus() == 2) {
            throw new BusinessException("该订单退款正在审核中,请勿重复申请");
        }

        // 查询订单详情
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", param.getOrderId());
        
        if (StrUtil.isNotEmpty(param.getOrderDetailId())) {
            String[] detailIds = param.getOrderDetailId().split(",");
            detailQuery.in("id", (Object[]) detailIds);
        }
        
        List<OrderDetail> orderList = orderDetailMapper.selectList(detailQuery);
        
        // 处理退款数量
        Integer totalNum = 0;
        for (OrderDetail detail : orderList) {
            if (orderNumMap.containsKey(detail.getId())) {
                if (detail.getCartNum() > orderNumMap.get(detail.getId())) {
                    totalNum += orderNumMap.get(detail.getId());
                } else {
                    totalNum += detail.getCartNum();
                }
            } else {
                totalNum += detail.getCartNum();
            }
        }

        // 获取退款配置
        Map<String, String> refundConf = configHelper.get("shop_refund");
        
        // 判断是否可以选择数量
        boolean canSelectNum = false;
        if (orderList.size() == 1 && orderList.get(0).getCartNum() > 1) {
            canSelectNum = true;
        }

        // 检查是否已过申请有效期
        if (order.getReceivedTime() != null) {
            String validateDayStr = refundConf.getOrDefault("refund_validate_day", "7");
            int validateDay = Integer.parseInt(validateDayStr);
            if (order.getReceivedTime().plusDays(validateDay).isBefore(LocalDateTime.now())) {
                throw new BusinessException("抱歉，该订单已过售后申请时效");
            }
        }

        // 构建响应数据
        OrderRefundTrailResponseVo vo = new OrderRefundTrailResponseVo();
        
        // 设置订单信息
        OrderRefundTrailResponseVo.OrderInfoVo orderInfoVo = new OrderRefundTrailResponseVo.OrderInfoVo();
        BeanUtils.copyProperties(order, orderInfoVo);
        orderInfoVo.setReceivedTime(order.getReceivedTime() != null ? order.getReceivedTime().toString() : null);
        vo.setOrderInfo(orderInfoVo);
        
        // 设置订单商品列表
        List<OrderRefundTrailResponseVo.OrderDetailVo> orderDetailVoList = new ArrayList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (OrderDetail detail : orderList) {
            OrderRefundTrailResponseVo.OrderDetailVo detailVo = new OrderRefundTrailResponseVo.OrderDetailVo();
            BeanUtils.copyProperties(detail, detailVo);
            detailVo.setLogo(imagesHelper.getGoodsLogoStr(detailVo.getLogo(), storeDomain));
            orderDetailVoList.add(detailVo);
        }
        vo.setOrderList(orderDetailVoList);
        
        vo.setRefundConf(refundConf);
        vo.setTotalNum(totalNum);
        vo.setCanSelectNum(canSelectNum);

        return vo;
    }

    /**
     * 申请退款
     * @param param 请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doRefundOrder(OrderRefundRequestVo param) {
        // 获取当前用户信息
        var userInfo = frontUserHelper.getUserInfo();
        // 验证退款数量
        if (param.getRefundNum() != null && param.getRefundNum() <= 0) {
            throw new BusinessException("退款数量需大于0");
        }
        
        // 查询订单信息
        QueryWrapper<Order> orderQuery = new QueryWrapper<>();
        orderQuery.eq("id", param.getOrderId())
                .in("status", 3, 4, 5, 6)
                .eq("user_id", userInfo.getId());
        Order order = orderMapper.selectOne(orderQuery);
        
        if (order == null) {
            throw new BusinessException("订单异常无法退款");
        }
        
        // 检查退款状态
        if (order.getRefundStatus() == 2) {
            throw new BusinessException("该订单已经申请了退款,请耐心等待审批");
        }
        
        if (order.getRefundStatus() == 3) {
            throw new BusinessException("该订单无法再次申请退款");
        }
        
        // 检查是否已过申请有效期
        if (order.getReceivedTime() != null) {
            Map<String, String> refundConf = configHelper.get("shop_refund");
            String validateDayStr = refundConf.getOrDefault("refund_validate_day", "7");
            int validateDay = Integer.parseInt(validateDayStr);
            
            if (order.getReceivedTime().plusDays(validateDay).isBefore(LocalDateTime.now())) {
                // 设置为不可退款
                Order updateOrder = new Order();
                updateOrder.setId(param.getOrderId());
                updateOrder.setRefundStatus(3);
                updateOrder.setUpdateTime(LocalDateTime.now());
                orderMapper.updateById(updateOrder);
                
                throw new BusinessException("抱歉，该订单已过售后申请时效");
            }
        }
        
        // 查询订单详情
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", param.getOrderId())
                .eq("refunded_flag", 1);
        List<OrderDetail> orderDetailList = orderDetailMapper.selectList(detailQuery);
        
        // 判断是否是全部退款还是部分退款
        List<OrderRefundRequestVo.OrderNumData> orderNumDataList = param.getOrderNumData();
        if (orderDetailList.size() == orderNumDataList.size()) {
            // 构建退款数量映射
            Map<Integer, Integer> orderNumDataMap = new HashMap<>();
            for (OrderRefundRequestVo.OrderNumData data : orderNumDataList) {
                orderNumDataMap.put(data.getOrderDetailId(), data.getNum());
            }
            
            // 检查是否全部商品都申请退款且数量一致
            boolean isFullRefund = true;
            for (OrderDetail detail : orderDetailList) {
                if (!orderNumDataMap.containsKey(detail.getId()) ||
                    !orderNumDataMap.get(detail.getId()).equals(detail.getCartNum())) {
                    isFullRefund = false;
                    break;
                }
            }
            
            if (isFullRefund) {
                // 整单退款
                processFullRefund(param, userInfo, order);
            } else {
                // 部分退款
                processPartialRefund(param, userInfo, order, orderDetailList);
            }
        } else {
            // 部分退款
            processPartialRefund(param, userInfo, order, orderDetailList);
        }
    }
    
    /**
     * 处理整单退款
     * @param param 请求参数
     * @param userInfo 用户信息
     * @param order 订单信息
     */
    private void processFullRefund(OrderRefundRequestVo param, UserSimpleDataVo userInfo, Order order) {
        // 更新订单退款状态
        Order updateOrder = new Order();
        updateOrder.setId(param.getOrderId());
        updateOrder.setRefundStatus(2); // 审批中
        updateOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);
        
        // 创建退款记录
        OrderRefund refund = new OrderRefund();
        refund.setOrderId(param.getOrderId());
        refund.setOrderNo(order.getOrderNo());
        refund.setRefundOrderNo(ToolUtils.generateOrderNo("RF"));
        refund.setUserId(userInfo.getId());
        refund.setUserName(userInfo.getNickname());
        refund.setStep(2);
        refund.setRefundType(param.getRefundType());
        refund.setRefundWay(1); // 整单退
        refund.setRefundPrice(order.getPayPrice());
        refund.setRefundNum(order.getTotalNum());
        refund.setApplyRefundReason(param.getApplyRefundReason());
        refund.setRefundImg(param.getRefundImg());
        refund.setRemark(param.getRemark());
        refund.setStatus(1); // 待审批
        refund.setCreateTime(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        
        // 设置退款商品数据
        if (param.getOrderNumData() != null) {
            Map<String, Object> applyRefundData = new HashMap<>();
            applyRefundData.put("orderNumData", param.getOrderNumData());
            refund.setApplyRefundData(JSONUtil.toJsonStr(applyRefundData));
        }
        
        orderRefundMapper.insert(refund);
    }
    
    /**
     * 处理部分退款
     * @param param 请求参数
     * @param userInfo 用户信息
     * @param order 订单信息
     * @param orderDetailList 订单详情列表
     */
    private void processPartialRefund(OrderRefundRequestVo param, UserSimpleDataVo userInfo,
                                     Order order, List<OrderDetail> orderDetailList) {
        // 更新订单退款状态
        Order updateOrder = new Order();
        updateOrder.setId(param.getOrderId());
        updateOrder.setRefundStatus(2); // 审批中
        updateOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);
        
        // 构建退款数量映射
        Map<Integer, Integer> detailId2Num = new HashMap<>();
        int refundNum = 0;
        for (OrderRefundRequestVo.OrderNumData data : param.getOrderNumData()) {
            refundNum += data.getNum();
            detailId2Num.put(data.getOrderDetailId(), data.getNum());
        }
        
        // 计算退款金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalCouponAmount = BigDecimal.ZERO;
        BigDecimal totalDiscountAmount = BigDecimal.ZERO;
        
        for (OrderDetail detail : orderDetailList) {
            if (!detailId2Num.containsKey(detail.getId())) {
                continue;
            }
            
            Integer refundCount = detailId2Num.get(detail.getId());
            
            // 计算优惠券和会员折扣的分摊
            if (refundCount.equals(detail.getCartNum())) {
                // 全部退款
                totalCouponAmount = totalCouponAmount.add(detail.getCouponAmount());
                totalDiscountAmount = totalDiscountAmount.add(detail.getVipDiscount());
            } else {
                // 部分退款，按比例分摊
                BigDecimal couponRatio = new BigDecimal(refundCount).divide(new BigDecimal(detail.getCartNum()), 8, RoundingMode.HALF_UP);
                BigDecimal discountRatio = couponRatio;
                
                totalCouponAmount = totalCouponAmount.add(
                    detail.getCouponAmount().multiply(couponRatio).setScale(2, RoundingMode.HALF_UP));
                totalDiscountAmount = totalDiscountAmount.add(
                    detail.getVipDiscount().multiply(discountRatio).setScale(2, RoundingMode.HALF_UP));
            }
            
            // 计算商品金额
            totalAmount = totalAmount.add(
                detail.getPrice().multiply(new BigDecimal(refundCount)).setScale(2, RoundingMode.HALF_UP));
        }
        
        // 最终退款金额 = 商品金额 - 优惠券 - 会员折扣
        BigDecimal finalRefundPrice = totalAmount.subtract(totalCouponAmount).subtract(totalDiscountAmount);
        
        // 创建退款记录
        OrderRefund refund = new OrderRefund();
        refund.setOrderId(param.getOrderId());
        refund.setOrderNo(order.getOrderNo());
        refund.setRefundOrderNo(ToolUtils.generateOrderNo("RF"));
        refund.setUserId(userInfo.getId());
        refund.setUserName(userInfo.getNickname());
        refund.setStep(2);
        refund.setRefundType(param.getRefundType());
        refund.setRefundPrice(finalRefundPrice);
        refund.setRefundWay(2); // 部分退
        refund.setRefundNum(refundNum);
        refund.setApplyRefundReason(param.getApplyRefundReason());
        refund.setRefundImg(param.getRefundImg());
        refund.setRemark(param.getRemark());
        refund.setStatus(1); // 待审批
        refund.setCreateTime(LocalDateTime.now());
        refund.setUpdateTime(LocalDateTime.now());
        
        // 设置退款商品数据
        if (param.getOrderNumData() != null) {
            Map<String, Object> applyRefundData = new HashMap<>();
            applyRefundData.put("orderNumData", param.getOrderNumData());
            refund.setApplyRefundData(JSONUtil.toJsonStr(applyRefundData));
        }
        
        orderRefundMapper.insert(refund);
    }

    /**
     * 取消退款
     * @param id 退款ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRefund(Integer id) {
        // 获取当前用户信息
        var userInfo = frontUserHelper.getUserInfo();
        
        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", id)
                .eq("user_id", userInfo.getId())
                .eq("status", 1); // 待审批状态才能取消
        OrderRefund refund = orderRefundMapper.selectOne(refundQuery);
        
        if (refund == null) {
            throw new BusinessException("该订单无法取消退款");
        }

        // 更新退款状态
        OrderRefund updateRefund = new OrderRefund();
        updateRefund.setId(id);
        updateRefund.setStatus(4); // 取消
        updateRefund.setUpdateTime(LocalDateTime.now());
        orderRefundMapper.updateById(updateRefund);

        // 更新订单退款状态
        Order updateOrder = new Order();
        updateOrder.setId(refund.getOrderId());
        updateOrder.setRefundStatus(1); // 可以申请售后
        updateOrder.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(updateOrder);
    }

    /**
     * 提交退货快递信息
     * @param param 请求参数
     */
    @Override
    public void doRefundExpress(OrderRefundExpressRequestVo param) {
        if (StrUtil.isEmpty(param.getRefundExpressName()) || StrUtil.isEmpty(param.getRefundExpress())) {
            throw new BusinessException("快递名或快递单号不能为空");
        }

        // 获取当前用户信息
        var userInfo = frontUserHelper.getUserInfo();
        
        // 查询退款信息
        QueryWrapper<OrderRefund> refundQuery = new QueryWrapper<>();
        refundQuery.eq("id", param.getId()).eq("user_id", userInfo.getId());
        OrderRefund refund = orderRefundMapper.selectOne(refundQuery);
        
        if (refund == null) {
            throw new BusinessException("订单信息异常");
        }

        // 更新退货快递信息
        OrderRefund updateRefund = new OrderRefund();
        updateRefund.setId(param.getId());
        updateRefund.setRefundExpressName(param.getRefundExpressName());
        updateRefund.setRefundExpress(param.getRefundExpress());
        updateRefund.setStep(refund.getStep() + 1);
        updateRefund.setUpdateTime(LocalDateTime.now());

        orderRefundMapper.updateById(updateRefund);
    }
}