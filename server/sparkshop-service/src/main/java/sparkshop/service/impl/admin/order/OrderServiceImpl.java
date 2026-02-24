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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.OrderStatusEnum;
import sparkshop.common.enums.OrderTypeEnum;
import sparkshop.common.enums.PayStatusEnum;
import sparkshop.common.enums.PaymentEnum;
import sparkshop.common.utils.ToolUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import sparkshop.common.utils.WechatShippingUtil;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.order.*;
import sparkshop.service.entity.setting.SetExpress;
import sparkshop.service.entity.user.User;
import sparkshop.service.helper.AdminUserHelper;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.order.IOrderService;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.order.*;
import sparkshop.service.mapper.setting.SetExpressMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.vo.admin.login.AdminLoginDataVo;
import sparkshop.service.vo.admin.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.common.exception.BusinessException;

import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderRefundMapper orderRefundMapper;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private OrderExpressMapper orderExpressMapper;

    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private SetExpressMapper setExpressMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private AdminUserHelper adminUserHelper;

    /**
     * 获取订单列表
     * @param queryVo OrderQueryVo
     * @return PageResult<OrderVo>
     */
    @Override
    public PageResult<OrderVo> getOrderList(OrderQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        QueryWrapper<Order> queryWrapper = buildQueryWrapper(queryVo);
        queryWrapper.orderByDesc("id");
        Page<Order> orderRes = orderMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        List<Integer> orderIds = new ArrayList<>();
        List<OrderVo> orderVoList = new LinkedList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (Order order : orderRes.getRecords()) {

            OrderVo orderVo = new OrderVo();
            BeanUtils.copyProperties(order, orderVo);

            // 订单详情
            List<OrderDetail> orderDetailList = orderDetailMapper.selectList(new QueryWrapper<OrderDetail>()
                    .eq("order_id", order.getId()));

            if (CollectionUtils.isEmpty(orderDetailList)) {
                orderVo.setRefundedPrice(BigDecimal.ZERO); // 退款金额
            } else {
                List<OrderDetailVo> orderDetailVoList = new LinkedList<>();
                BigDecimal refundedPrice = BigDecimal.ZERO;
                for (OrderDetail orderDetail : orderDetailList) {
                    OrderDetailVo orderDetailVo = new OrderDetailVo();
                    BeanUtils.copyProperties(orderDetail, orderDetailVo);
                    orderDetailVo.setLogo(imagesHelper.getGoodsLogoStr(orderDetailVo.getLogo(), storeDomain));

                    orderDetailVoList.add(orderDetailVo);
                    refundedPrice = refundedPrice.add(orderDetail.getRefundedPrice()); // 退款金额
                }

                orderVo.setRefundedPrice(refundedPrice);
                orderVo.setDetail(orderDetailVoList);
            }

            // 订单用户信息
            User user = userMapper.selectById(order.getUserId());
            UserSimpleDataVo userSimpleDataVo = new UserSimpleDataVo();
            BeanUtils.copyProperties(user, userSimpleDataVo);
            orderVo.setUser(userSimpleDataVo);

            // 订单支付状态
            orderVo.setPayStatusText(PayStatusEnum.getMsgByCode(orderVo.getPayStatus()));
            // 支付方式
            orderVo.setPayWayText(PaymentEnum.getPayWayMsg(orderVo.getPayWay()));
            // 订单状态
            orderVo.setStatusText(OrderStatusEnum.getMsgByCode(orderVo.getStatus()));
            // 订单类型
            orderVo.setOrderText(OrderTypeEnum.getMsgByCode(orderVo.getType()));

            orderVo.setRefundStatus(0);
            orderVoList.add(orderVo);
            orderIds.add(order.getId());
        }

        // 查询这些订单的退款数据
        if (!orderIds.isEmpty()) {
            List<OrderRefund> orderRefundList = orderRefundMapper.selectList(new QueryWrapper<OrderRefund>()
                    .select("id,order_id,user_id,status,refund_type").eq("status", 1).in("order_id", orderIds));
            Map<Integer, OrderRefund> orderRefundMap = new HashMap<>();
            for (OrderRefund orderRefund : orderRefundList) {
                orderRefundMap.put(orderRefund.getOrderId(), orderRefund);
            }

            for (OrderVo order : orderVoList) {
                if (orderRefundMap.get(order.getId()) != null) {
                    OrderRefund orderRefund = orderRefundMap.get(order.getId());
                    order.setRefundId(orderRefund.getId());
                    order.setRefundStatus(orderRefund.getStatus());
                    order.setRefundType(orderRefund.getRefundType());
                }
            }
        }

        // 待发货数量
        long unDelivery = orderMapper.selectCount(new QueryWrapper<Order>().eq("status", 3).ne("pid", -1));
        Map<String, Object> extra = new HashMap<>();
        extra.put("unDelivery", unDelivery);

        return PageResult.iPageHandle(orderRes.getTotal(), pageNo, pageSize, orderVoList, extra);
    }

    /**
     * 获取订单详情
     * @param id Integer
     * @return OrderDetailDataVo
     */
    @Override
    public OrderDetailDataVo getOrderDetail(Integer id) {

        OrderDetailDataVo orderDetailDataVo = new OrderDetailDataVo();
        // 订单信息
        Order orderRes = orderMapper.selectById(id);
        OrderDetailInfoVo info = new OrderDetailInfoVo();
        BeanUtils.copyProperties(orderRes, info);

        // 退款信息
        RefundDataVo refundDataVo = new RefundDataVo();
        List<OrderDetailVo> goods = new LinkedList<>();
        BigDecimal price = BigDecimal.ZERO;
        BigDecimal num = BigDecimal.ZERO;
        BigDecimal refundAmount = BigDecimal.ZERO;

        // 订单详情
        List<OrderDetail> orderDetail = orderDetailMapper.selectList(new QueryWrapper<OrderDetail>().eq("order_id", id));
        List<OrderDetailVo> detail = new LinkedList<>();
        for (OrderDetail item : orderDetail) {
            OrderDetailVo orderDetailVo = new OrderDetailVo();
            BeanUtils.copyProperties(item, orderDetailVo);

            if (item.getRefundedPrice().compareTo(BigDecimal.ZERO) > 0) {
                goods.add(orderDetailVo);
                refundAmount = refundAmount.add(item.getRefundedPrice());
                price = refundAmount;
                num = num.add(item.getRefundedNum());
            }

            detail.add(orderDetailVo);
        }
        refundDataVo.setGoods(goods);
        refundDataVo.setPrice(price);
        refundDataVo.setNum(num);

        orderDetailDataVo.setRefund(refundDataVo);
        orderDetailDataVo.setRefundAmount(refundAmount);
        info.setDetail(detail);

        // 订单用户
        UserSimpleDataVo user = new UserSimpleDataVo();
        User userInfo = userMapper.selectById(info.getUserId());
        BeanUtils.copyProperties(userInfo, user);
        info.setUser(user);

        // 订单收货地址
        OrderAddressVo address = new OrderAddressVo();
        OrderAddress orderAddress = orderAddressMapper.selectOne(new QueryWrapper<OrderAddress>().eq("order_id", id));
        BeanUtils.copyProperties(orderAddress, address);
        info.setAddress(address);

        orderDetailDataVo.setInfo(info);

        // 订单三方物流信息
        OrderExpress orderExpress = orderExpressMapper.selectOne(new QueryWrapper<OrderExpress>().eq("order_id", id).eq("type", 1));
        if (orderExpress != null && orderExpress.getExpress() != null) {
            JSONObject expressDetail = JSONUtil.parseObj(orderExpress.getExpress());
            orderDetailDataVo.setDetail(expressDetail);
        }

        // 支付方式
        Map<Integer, String> payWay = new HashMap<>();
        for (PaymentEnum instance : PaymentEnum.values()) {
            payWay.put(instance.getCode(), instance.getMsg());
        }
        orderDetailDataVo.setPayWay(payWay);

        // 订单状态
        Map<Integer, String> status = new HashMap<>();
        for (PayStatusEnum instance : PayStatusEnum.values()) {
            status.put(instance.getCode(), instance.getMsg());
        }
        orderDetailDataVo.setStatus(status);

        return orderDetailDataVo;
    }

    /**
     * 获取状态变更日志
     * @param id Integer
     * @return OrderStatusChangeVo
     */
    @Override
    public List<OrderStatusChangeVo> getOrderStatusLog(Integer id) {

        List<OrderStatusChange> orderStatusChange = orderStatusChangeMapper.selectList(new QueryWrapper<OrderStatusChange>()
                .eq("order_id", id));

        return BeanUtil.copyToList(orderStatusChange, OrderStatusChangeVo.class);
    }

    /**
     * 导出订单
     * @param queryVo OrderQueryVo
     * @return List<String>
     */
    @Override
    public long getExcelPage(OrderQueryVo queryVo) {

        QueryWrapper<Order> queryWrapper = buildQueryWrapper(queryVo);
        long totalNum = orderMapper.selectCount(queryWrapper);
        long excelLineSize = 5000;

        return (long)Math.ceil((double) totalNum / excelLineSize);
    }

    /**
     * 导出订单
     * @param queryVo OrderQueryVo
     * @return List<List<String>>
     */
    @Override
    public List<List<String>> exportOrder(OrderQueryVo queryVo) {

        long pageSize = 5000;

        QueryWrapper<Order> queryWrapper = buildQueryWrapper(queryVo);
        queryWrapper.orderByDesc("id");
        Page<Order> orderRes = orderMapper.selectPage(new Page<>(queryVo.getPage(), pageSize), queryWrapper);

        List<List<String>> excelData = new LinkedList<>();
        List<String> excelHeader = new LinkedList<>();

        excelHeader.add("订单号");
        excelHeader.add("收货人姓名");
        excelHeader.add("收货人电话");
        excelHeader.add("收货地址");
        excelHeader.add("商品信息");
        excelHeader.add("总价格");
        excelHeader.add("实际支付");
        excelHeader.add("邮费");
        excelHeader.add("支付状态");
        excelHeader.add("支付时间");
        excelHeader.add("订单状态");
        excelHeader.add("下单时间");
        excelHeader.add("用户备注");
        excelData.add(excelHeader);

        for (Order order : orderRes.getRecords()) {

            // 订单详情
            List<OrderDetail> orderDetailList = orderDetailMapper.selectList(new QueryWrapper<OrderDetail>()
                    .eq("order_id", order.getId()));
            // 商品信息
            StringBuilder nameStr = new StringBuilder();
            for (OrderDetail detail : orderDetailList) {
                if (StringUtils.isNotBlank(detail.getRule())) {
                    nameStr.append(detail.getGoodsName()).append(" [").append(detail.getCartNum()).append("件 | ").append(detail.getRule()).append("]\r\n");
                } else {
                    nameStr.append(detail.getGoodsName()).append(" [").append(detail.getCartNum()).append("件]\r\n");
                }
            }

            // 查询地址信息
            OrderAddress orderAddress = orderAddressMapper.selectOne(new QueryWrapper<OrderAddress>().eq("order_id", order.getId()));

            List<String> excelRowData = new LinkedList<>();
            excelRowData.add(order.getOrderNo());
            excelRowData.add(orderAddress.getUserName());
            excelRowData.add(orderAddress.getPhone());
            excelRowData.add(orderAddress.getProvince() + orderAddress.getCity() + orderAddress.getCounty() + orderAddress.getDetail());
            excelRowData.add(nameStr.toString());
            excelRowData.add(order.getOrderPrice().toString());
            excelRowData.add(order.getPayPrice().toString());
            excelRowData.add(order.getPayPostage().toString());
            excelRowData.add(PayStatusEnum.getMsgByCode(order.getPayStatus()));
            excelRowData.add(order.getPayTime().toString());
            excelRowData.add(OrderStatusEnum.getMsgByCode(order.getStatus()));
            excelRowData.add(order.getCreateTime().toString());
            excelRowData.add(order.getRemark());

            excelData.add(excelRowData);
        }

        return excelData;
    }

    /**
     * 关闭订单
     * @param orderId Integer
     */
    @Override
    public void closeOrder(Integer orderId) {

        Order order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatusEnum.CLOSE.getCode());
        order.setCloseTime(ToolUtils.nowDateTime());

        orderMapper.updateById(order);
    }

    /**
     * 获取发货信息
     * @param orderId Integer
     * @return ExpressInfoVo
     */
    @Override
    public ExpressInfoVo getExpressInfo(Integer orderId) {

        ExpressInfoVo expressInfoVo = new ExpressInfoVo();
        // 获取物流公司列表
        List<SetExpress> expressList = setExpressMapper.selectList(Wrappers.<SetExpress>lambdaQuery()
                .eq(SetExpress::getStatus, 1)
                .orderByAsc(SetExpress::getId));
        List<ExpressInfoVo.ExpressItemVo> expressItemVoList = new LinkedList<>();
        for (SetExpress express : expressList) {
            ExpressInfoVo.ExpressItemVo expressItemVo = new ExpressInfoVo.ExpressItemVo();
            expressItemVo.setName(express.getName());
            expressItemVo.setCode(express.getCode());
            expressItemVoList.add(expressItemVo);
        }
        
        // 获取订单详情
        OrderDetail orderDetail = orderDetailMapper.selectOne(new QueryWrapper<OrderDetail>()
                .eq("order_id", orderId));
        
        // 获取商品信息
        Goods goods = goodsMapper.selectById(orderDetail.getGoodsId());
        
        expressInfoVo.setExpress(expressItemVoList);
        expressInfoVo.setOrderId(orderId);
        expressInfoVo.setGoodsType(goods.getType());
        
        return expressInfoVo;
    }

    /**
     * 处理发货
     * @param doExpressVo DoExpressVo
     */
    @Override
    public void doExpress(DoExpressVo doExpressVo) {
        // 参数校验
        if ("1".equals(doExpressVo.getType()) &&
            (StrUtil.isEmpty(doExpressVo.getDeliveryName()) ||
                    StrUtil.isEmpty(doExpressVo.getDeliveryCode()))) {
            throw new BusinessException("快递公司和快递单号不能为空");
        }

        // 如果是无需快递，清空快递信息
        if ("2".equals(doExpressVo.getType())) {
            doExpressVo.setDeliveryName("");
            doExpressVo.setDeliveryCode("");
            doExpressVo.setDeliveryNo("");
        }

        // 查询订单信息
        Order order = orderMapper.selectOne(new QueryWrapper<Order>()
                .eq("id", doExpressVo.getOrderId())
                .eq("status", 3)
                .eq("is_del", 1));
        if (order == null) {
            throw new BusinessException("该订单异常，发货失败。");
        }

        // 检查是否有售后未处理
        OrderRefund orderRefund = orderRefundMapper.selectOne(new QueryWrapper<OrderRefund>()
                .eq("status", 1)
                .eq("order_id", doExpressVo.getOrderId()));
        if (orderRefund != null) {
            throw new BusinessException("该订单有售后未处理，请先处理售后订单！");
        }

        // 更新订单状态
        Order updateOrder = new Order();
        updateOrder.setId(doExpressVo.getOrderId());
        updateOrder.setDeliveryName(doExpressVo.getDeliveryName());
        updateOrder.setDeliveryCode(doExpressVo.getDeliveryCode());
        updateOrder.setDeliveryNo(doExpressVo.getDeliveryNo());
        updateOrder.setStatus(4); // 待收货
        updateOrder.setDeliveryTime(ToolUtils.nowDateTime());
        orderMapper.updateById(updateOrder);

        // 记录订单状态变更
        OrderStatusChange orderStatusChange = new OrderStatusChange();
        orderStatusChange.setOrderId(doExpressVo.getOrderId());
        orderStatusChange.setOriginalStatus(3); // 待发货
        orderStatusChange.setNewStatus(4); // 待收货
        orderStatusChange.setMsg("该订单已经发货");
        AdminLoginDataVo adminUser = adminUserHelper.getUserInfo();
        orderStatusChange.setOperatorId(adminUser.getAdminId());
        orderStatusChange.setOperatorName(adminUser.getNickname());
        orderStatusChange.setCreateTime(ToolUtils.nowDateTime());
        orderStatusChangeMapper.insert(orderStatusChange);

        // 如果是快递发货，记录物流信息
        if ("1".equals(doExpressVo.getType())) {
            OrderExpress orderExpress = new OrderExpress();
            orderExpress.setOrderId(doExpressVo.getOrderId());
            orderExpress.setType(1); // 发货物流
            orderExpress.setEndFlag(2); // 未完成
            orderExpress.setCreateTime(ToolUtils.nowDateTime());
            orderExpressMapper.insert(orderExpress);
        }

        // 同步到微信
        if (order.getPayWay().equals(1) && order.getSource().equals("miniapp")) {

            WechatShippingUtil shippingUtil = new WechatShippingUtil();
            Map<String, String> miniAppConfig = configHelper.get("miniapp");
            shippingUtil.setConfig(miniAppConfig.get("miniapp_app_id"), miniAppConfig.get("miniapp_app_secret"));
            // 设置跳转地址
            shippingUtil.setMsgJumpPath("pages/order/detail?id=" + order.getId() + "&order_no=" + order.getOrderNo());
            // 发货信息录入接口
            User userInfo = userMapper.selectById(order.getUserId());
            OrderAddress orderAddressInfo = orderAddressMapper.selectOne(new QueryWrapper<OrderAddress>()
                    .eq("order_id", order.getId()).select("phone"));
            Map<String, String> payInfo = configHelper.get("wechat_pay");
            int logisticsType = 1;
            List<OrderDetail> orderDetailList = orderDetailMapper.selectList(new QueryWrapper<OrderDetail>().eq("order_id", order.getId()));
            String desc = "";
            if (orderDetailList.size() > 1) {
                desc = orderDetailList.get(0).getGoodsName() + "等商品";
            } else {
                desc = orderDetailList.get(0).getGoodsName();
            }
            // 是否是虚拟物品
            Goods goodsInfo = goodsMapper.selectById(orderDetailList.get(0).getGoodsId());
            if (!goodsInfo.getType().equals(1)) {
                logisticsType = 3;
            }

            // 如果你选择了无需物流，按照自提处理
            if (goodsInfo.getType().equals(2)) {
                logisticsType = 4;
            }

            Map<String, Object> shipping = new HashMap<>();
            shipping.put("express_company", !StrUtil.isEmpty(doExpressVo.getDeliveryCode()) ? doExpressVo.getDeliveryCode() : "");
            shipping.put("tracking_no", !StrUtil.isEmpty(doExpressVo.getDeliveryNo()) ? doExpressVo.getDeliveryNo() : "");
            shipping.put("item_desc", desc);
            if (orderAddressInfo != null) {
                Map<String, String> contact = new HashMap<>();
                contact.put("receiver_contact", orderAddressInfo.getPhone());
                shipping.put("contact", contact);
            }

            shippingUtil.uploadShipping(payInfo.get("wechat_pay_mchid"), order.getPayOrderNo(), logisticsType, userInfo.getOpenId(), shipping);
        }
    }

    /**
     * 构建查询条件
     * @param queryVo OrderQueryVo
     * @return QueryWrapper<Order>
     */
    private QueryWrapper<Order> buildQueryWrapper(OrderQueryVo queryVo) {

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("pid", 0);

        if (queryVo.getType() != null && queryVo.getType() > 0) {
            if (queryVo.getType().equals(5)) {
                queryWrapper.eq("is_del", 2);
            } else {
                queryWrapper.eq("is_del", 1).eq("type", queryVo.getType());
            }
        }

        if (queryVo.getStatus() != null && queryVo.getStatus() > 0) {
            queryWrapper.eq("status", queryVo.getStatus());
        }

        if (queryVo.getPay_status() != null && queryVo.getPay_status() > 0) {
            queryWrapper.eq("pay_status", queryVo.getPay_status());
        }

        if (!StringUtils.isEmpty(queryVo.getOrder_no())) {
            queryWrapper.eq("order_no", queryVo.getOrder_no());
        }

        if (!StringUtils.isEmpty(queryVo.getPay_order_no())) {
            queryWrapper.eq("pay_order_no", queryVo.getPay_order_no());
        }

        if (queryVo.getPay_way() != null && queryVo.getPay_way() > 0) {
            queryWrapper.eq("pay_way", queryVo.getPay_way());
        }

        if (queryVo.getUser_id() != null && queryVo.getUser_id() > 0) {
            queryWrapper.eq("user_id", queryVo.getUser_id());
        }

        if (!CollectionUtils.isEmpty(queryVo.getCreate_time())) {
            queryWrapper.between("create_time", queryVo.getCreate_time().get(0) + " 00:00:00", queryVo.getCreate_time().get(1) + " 23:59:59");
        }

        return queryWrapper;
    }
}
