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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.IpUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.cart.Cart;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.entity.order.*;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserAddress;
import sparkshop.service.entity.user.UserLabelRelation;
import sparkshop.service.entity.user.UserLevel;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.entity.coupon.CouponGoods;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.front.order.CouponCalcResultVo;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.helper.PaymentUtils;
import sparkshop.service.extend.payment.PayByPlatform;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.intefaces.front.order.IFrontOrderService;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.mapper.cart.CartMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.mapper.order.*;
import sparkshop.service.mapper.setting.SetCityMapper;
import sparkshop.service.mapper.user.UserAddressMapper;
import sparkshop.service.mapper.user.UserLabelRelationMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.mapper.user.UserLevelMapper;
import sparkshop.service.mapper.website.ShippingTemplatesMapper;
import sparkshop.service.mapper.website.ShippingTemplatesRegionMapper;
import sparkshop.service.vo.front.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.entity.setting.SetCity;
import sparkshop.service.entity.website.ShippingTemplatesRegion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FrontOrderServiceImpl implements IFrontOrderService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private PaymentUtils paymentUtils;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserLevelMapper userLevelMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderAddressMapper orderAddressMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderPayLogMapper orderPayLogMapper;

    @Autowired
    private OrderStatusChangeMapper orderStatusChangeMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private UserLabelRelationMapper userLabelRelationMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    @Autowired
    private PayByPlatform payByPlatform;

    @Autowired
    private ShippingTemplatesMapper shippingTemplatesMapper;

    @Autowired
    private ShippingTemplatesRegionMapper shippingTemplatesRegionMapper;

    @Autowired
    private SetCityMapper setCityMapper;

    @Autowired
    private sparkshop.service.mapper.coupon.CouponMapper couponMapper;

    @Autowired
    private sparkshop.service.mapper.coupon.CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private sparkshop.service.mapper.coupon.CouponGoodsMapper couponGoodsMapper;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 准备下单
     * @param param 订单参数
     * @return OrderIndexResponseVo
     */
    @Override
    public OrderIndexResponseVo prepareOrderParam(OrderIndexRequestVo param) {

        try {
            if (param == null || CollectionUtils.isEmpty(param.getOrderData())) {
                throw new BusinessException("订单数据不能为空");
            }

            List<OrderIndexRequestVo.OrderDataItem> orderData = param.getOrderData();
            List<Integer> goodsIds = new ArrayList<>();
            List<Map<String, Object>> trail = new ArrayList<>();
            List<Integer> cartIds = new ArrayList<>();
            int orderType = 0; // 订单类型
            Map<String, String> storeDomain = configHelper.getStoreUrlMap();

            // 提取商品ID、购物车ID，构建轨迹数据
            for (OrderIndexRequestVo.OrderDataItem item : orderData) {
                goodsIds.add(item.getId());
                
                if (item.getCartId() != null) {
                    cartIds.add(item.getCartId());
                }

                Map<String, Object> trailItem = new HashMap<>();
                trailItem.put("goodsId", item.getId());
                trailItem.put("ruleId", item.getRuleId() != null ? item.getRuleId() : 0);
                trailItem.put("num", item.getNum());
                trail.add(trailItem);

                // 订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单
                orderType = item.getOrderType() != null ? item.getOrderType() : 1;
            }

            // 查询商品信息
            QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
            goodsQueryWrapper.in("id", goodsIds);
            List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);

            if (CollectionUtils.isEmpty(goodsList)) {
                throw new BusinessException("您购买的商品已下架");
            }

            // 构建商品ID到商品信息的映射
            Map<Integer, Goods> goodsId2Info = goodsList.stream()
                    .collect(Collectors.toMap(Goods::getId, goods -> goods));

            // 构建购买商品列表
            List<OrderIndexResponseVo.BuyGoodsItem> buyGoods = new ArrayList<>();
            for (OrderIndexRequestVo.OrderDataItem item : orderData) {
                Goods goodsInfo = goodsId2Info.get(item.getId());
                if (goodsInfo == null) {
                    continue;
                }

                // 规格信息
                OrderIndexResponseVo.RuleInfo ruleInfo;
                if (goodsInfo.getSpec() == 1) {
                    // 单规格商品
                    BigDecimal price = orderType != 1 ? BigDecimal.ZERO : goodsInfo.getPrice();
                    
                    ruleInfo = new OrderIndexResponseVo.RuleInfo();
                    ruleInfo.setId(0);
                    ruleInfo.setSku("");
                    ruleInfo.setImage(imagesHelper.getGoodsLogoByString(goodsInfo.getSliderImage(), storeDomain));
                    ruleInfo.setPrice(price);
                } else {
                    // 多规格商品
                    QueryWrapper<GoodsRuleExtend> ruleQueryWrapper = new QueryWrapper<>();
                    ruleQueryWrapper.eq("goods_id", item.getId());
                    if (item.getRuleId() != null) {
                        ruleQueryWrapper.eq("id", item.getRuleId());
                    }
                    GoodsRuleExtend goodsRuleExtend = goodsRuleExtendMapper.selectOne(ruleQueryWrapper);
                    
                    if (goodsRuleExtend == null) {
                        throw new BusinessException("商品规格信息错误");
                    }
                    
                    ruleInfo = new OrderIndexResponseVo.RuleInfo();
                    ruleInfo.setId(goodsRuleExtend.getId());
                    ruleInfo.setSku(goodsRuleExtend.getSku());
                    ruleInfo.setImage(imagesHelper.getGoodsLogoByString(goodsInfo.getSliderImage(), storeDomain));
                    
                    // 不是普通订单，价格重新计算
                    BigDecimal price = orderType != 1 ? BigDecimal.ZERO : goodsRuleExtend.getPrice();
                    ruleInfo.setPrice(price);
                }

                // 构建商品信息
                OrderIndexResponseVo.GoodsInfo goodsVo = new OrderIndexResponseVo.GoodsInfo();
                goodsVo.setId(goodsInfo.getId());
                goodsVo.setType(goodsInfo.getType());
                goodsVo.setName(goodsInfo.getName());
                goodsVo.setUnit(goodsInfo.getUnit());
                goodsVo.setSliderImage(imagesHelper.getGoodsLogoByString(goodsInfo.getSliderImage(), storeDomain));
                goodsVo.setSpec(goodsInfo.getSpec());
                goodsVo.setPrice(goodsInfo.getPrice());

                // 构建购买商品项
                OrderIndexResponseVo.BuyGoodsItem buyGoodsItem = new OrderIndexResponseVo.BuyGoodsItem();
                buyGoodsItem.setGoods(goodsVo);
                buyGoodsItem.setRuleInfo(ruleInfo);
                buyGoodsItem.setNum(item.getNum());
                buyGoods.add(buyGoodsItem);
            }

            // 构建响应数据
            OrderIndexResponseVo responseVo = new OrderIndexResponseVo();
            responseVo.setBuyGoods(buyGoods);
            responseVo.setTrail(JSONUtil.toJsonStr(trail));
            responseVo.setCartIds(cartIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
            
            // 支付方式配置
            Map<String, Object> payWayMap = configHelper.getPayWay();
            responseVo.setPayWayMap(payWayMap.get("payWayMap"));
            responseVo.setPayWay(payWayMap.get("payWay"));
            responseVo.setType(orderType);
            
            // 会员配置
            OrderIndexResponseVo.VipConf vipConf = new OrderIndexResponseVo.VipConf();
            Map<String, String> vipDbConf = configHelper.get("shop_user_level");
            vipConf.setUserLevelOpen(vipDbConf.get("user_level_open"));
            vipConf.setGivePoints(vipDbConf.get("give_points"));
            vipConf.setSignGivePoints(vipDbConf.get("sign_give_points"));
            responseVo.setVipConf(vipConf);

            return responseVo;
        } catch (Exception e) {
            throw new BusinessException("订单异常: " + e.getMessage());
        }
    }

    /**
     * 试算订单
     * @param trailVo 试算参数
     * @return OrderTrailResponseVo
     */
    @Override
    public OrderTrailResponseVo doTrial(OrderTrailRequestVo trailVo) {

        if (trailVo == null || CollectionUtils.isEmpty(trailVo.getGoods())) {
            throw new BusinessException("商品信息不能为空");
        }

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请登录");
        }
        int userId = userInfo.getId();

        List<Integer> goodsIds = new ArrayList<>();
        Map<Integer, BigDecimal> goods2Price = new HashMap<>(); // 每种商品的价格
        int totalCount = 0;

        // 验证商品数量并提取商品ID
        for (OrderTrailRequestVo.GoodsItem goodsItem : trailVo.getGoods()) {
            goodsIds.add(goodsItem.getGoodsId());
            if (goodsItem.getNum() <= 0) {
                throw new BusinessException("商品数量有误");
            }
            totalCount += goodsItem.getNum();
        }

        // 查询商品信息
        QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
        goodsQueryWrapper.in("id", goodsIds);
        List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);

        if (CollectionUtils.isEmpty(goodsList)) {
            throw new BusinessException("该商品已下架无法购买");
        }

        // 构建商品ID到商品信息的映射
        Map<Integer, Goods> goodsId2Info = goodsList.stream()
                .collect(Collectors.toMap(Goods::getId, goods -> goods));

        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalVolume = BigDecimal.ZERO;
        Map<Integer, Map<String, Object>> goodsPostage = new HashMap<>(); // 商品运费信息
        Integer goodsType = 0;

        // 计算商品总价、重量、体积
        for (OrderTrailRequestVo.GoodsItem goodsItem : trailVo.getGoods()) {
            Goods goodsInfo = goodsId2Info.get(goodsItem.getGoodsId());
            if (goodsInfo == null) {
                continue;
            }

            goodsType = goodsInfo.getType();
            BigDecimal price;
            BigDecimal weight;
            BigDecimal volume;

            // 根据商品规格获取价格、重量、体积
            if (goodsInfo.getSpec() == 1) {
                // 单规格商品
                price = goodsInfo.getPrice();
                weight = goodsInfo.getWeight() != null ? goodsInfo.getWeight() : BigDecimal.ZERO;
                volume = goodsInfo.getVolume() != null ? goodsInfo.getVolume() : BigDecimal.ZERO;
            } else {
                // 多规格商品
                QueryWrapper<GoodsRuleExtend> ruleQueryWrapper = new QueryWrapper<>();
                ruleQueryWrapper.eq("goods_id", goodsItem.getGoodsId());
                if (goodsItem.getRuleId() != null) {
                    ruleQueryWrapper.eq("id", goodsItem.getRuleId());
                }
                GoodsRuleExtend goodsRuleExtend = goodsRuleExtendMapper.selectOne(ruleQueryWrapper);

                if (goodsRuleExtend == null) {
                    throw new BusinessException("商品规格信息错误");
                }

                price = goodsRuleExtend.getPrice();
                weight = goodsRuleExtend.getWeight() != null ? goodsRuleExtend.getWeight() : BigDecimal.ZERO;
                volume = goodsRuleExtend.getVolume() != null ? goodsRuleExtend.getVolume() : BigDecimal.ZERO;
            }

            // 计算总价、重量、体积
            BigDecimal itemTotalPrice = price.multiply(new BigDecimal(goodsItem.getNum()));
            BigDecimal itemWeight = weight.multiply(new BigDecimal(goodsItem.getNum()));
            BigDecimal itemVolume = volume.multiply(new BigDecimal(goodsItem.getNum()));

            totalPrice = totalPrice.add(itemTotalPrice);
            totalWeight = totalWeight.add(itemWeight);
            totalVolume = totalVolume.add(itemVolume);

            // 记录每种商品的价格
            if (goods2Price.containsKey(goodsItem.getGoodsId())) {
                goods2Price.put(goodsItem.getGoodsId(), goods2Price.get(goodsItem.getGoodsId()).add(itemTotalPrice));
            } else {
                goods2Price.put(goodsItem.getGoodsId(), itemTotalPrice);
            }

            // 按商品整理运费模板信息
            if (goodsPostage.containsKey(goodsItem.getGoodsId())) {
                Map<String, Object> postageInfo = goodsPostage.get(goodsItem.getGoodsId());
                postageInfo.put("num", (Integer) postageInfo.get("num") + goodsItem.getNum());
                postageInfo.put("weight", ((BigDecimal) postageInfo.get("weight")).add(itemWeight));
                postageInfo.put("volume", ((BigDecimal) postageInfo.get("volume")).add(itemVolume));
            } else {
                Map<String, Object> postageInfo = new HashMap<>();
                postageInfo.put("freight", goodsInfo.getFreight());
                postageInfo.put("num", goodsItem.getNum());
                postageInfo.put("weight", itemWeight);
                postageInfo.put("volume", itemVolume);
                postageInfo.put("postage", goodsInfo.getPostage() != null ? goodsInfo.getPostage() : BigDecimal.ZERO);
                postageInfo.put("shipping_tpl_id", goodsInfo.getShippingTplId());
                goodsPostage.put(goodsItem.getGoodsId(), postageInfo);
            }
        }

        // 计算运费
        BigDecimal postage = BigDecimal.ZERO;
        if (goodsType != 2) { // 虚拟商品不计算运费
            postage = calculatePostage(goodsPostage, trailVo.getAddressId());
            if (postage.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("系统异常");
            }
        }

        // 计算VIP优惠
        BigDecimal vipDiscountAmount = BigDecimal.ZERO;
        if (trailVo.getOrderType() != null && trailVo.getOrderType() == 1) {
            vipDiscountAmount = calculateUserVip(totalPrice, userId);
        }

        BigDecimal orderPrice = totalPrice.subtract(vipDiscountAmount);

        // 优惠券抵扣金额
        CouponCalcResultVo couponResult = calculateCoupon(trailVo, totalPrice, goods2Price, userId);
        BigDecimal couponAmount = couponResult.getCouponAmount();

        if (orderPrice.compareTo(BigDecimal.ZERO) < 0) {
            orderPrice = BigDecimal.ZERO;
        } else {
            // 剩下的订单小于优惠券金额，则
            if (orderPrice.compareTo(couponAmount) < 0) {
                couponAmount = orderPrice;
                orderPrice = BigDecimal.ZERO;
            } else {
                orderPrice = orderPrice.subtract(couponAmount);
            }
        }

        // 获取用户余额
        User user = userMapper.selectById(userId);
        BigDecimal userBalance = user != null && user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;

        // 构建响应数据
        OrderTrailResponseVo responseVo = new OrderTrailResponseVo();
        responseVo.setCount(totalCount);
        responseVo.setTotalPrice(totalPrice.setScale(2, RoundingMode.HALF_UP));
        responseVo.setCoupon(couponAmount.setScale(2, RoundingMode.HALF_UP));
        responseVo.setCouponType(couponResult.getType());
        responseVo.setCouponGoodsIds(couponResult.getGoodsId());
        responseVo.setPostage(postage.setScale(2, RoundingMode.HALF_UP));
        responseVo.setVipDiscount(vipDiscountAmount.setScale(2, RoundingMode.HALF_UP));
        responseVo.setRealPay(orderPrice.add(postage).setScale(2, RoundingMode.HALF_UP));
        responseVo.setUserBalance(userBalance);

        return responseVo;
    }

    /**
     * 创建订单
     * @param trailVo 试算参数
     * @return Object
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object createOrder(OrderTrailRequestVo trailVo) {

        if (CollectionUtils.isEmpty(trailVo.getGoods())) {
            throw new BusinessException("购买商品信息错误");
        }

        if (StrUtil.isEmpty(trailVo.getPayWay())) {
            throw new BusinessException("请先开启支付");
        }

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "请登录");
        }
        Integer userId = userInfo.getId();

        trailVo.setPlatform(StrUtil.isEmpty(IpUtils.getPlatform()) ? "pc" : IpUtils.getPlatform());
        // 创建订单
        OrderCreateReturnVo orderParam = dealCreateOrder(trailVo, userId);

        List<Map<String, Object>> orderGoodsList = new LinkedList<>();
        orderParam.getOrderGoodsList().forEach((index, Obj) -> {
            orderGoodsList.add(Obj);
        });
        // 处理购物车
        if (!StrUtil.isEmpty(trailVo.getCartId())) {
            LambdaQueryWrapper<Cart> cartQuery = new LambdaQueryWrapper<>();
            cartQuery.eq(Cart::getUserId, userId);
            cartQuery.in(Cart::getId, Arrays.asList(trailVo.getCartId().split(",")));
            cartMapper.delete(cartQuery);
        }

        User user = userMapper.selectById(userId);

        try {

            // 无需实际支付的
            if (orderParam.getCalcParam().getRealPay().equals(BigDecimal.ZERO)) {

                Map<String, Object> orderInfo = new HashMap<>();
                orderInfo.put("id", orderParam.getOrderId());
                orderInfo.put("pay_order_no", orderParam.getPayOrderNo());
                orderInfo.put("user_id", userId);
                orderInfo.put("order_price", BigDecimal.ZERO);
                orderInfo.put("pay_price", BigDecimal.ZERO);
                
                completeOrder(orderInfo);
                return "241039";
            } else {

                Map<String, String> baseConfig = configHelper.get("base");
                // 如果需要支付，则根据目前的情况拉起三方
                IPaymentService payProvider = paymentServiceFactory.getPaymentService(paymentUtils.getPayTypeMap()
                        .get(trailVo.getPayWay()));
                PaymentCreateRequest payParam = new PaymentCreateRequest();
                payParam.setOutTradeNo(orderParam.getPayOrderNo());
                payParam.setClientIp(IpUtils.getIpAddress());
                payParam.setTotalAmount(orderParam.getCalcParam().getRealPay());
                payParam.setSubject(orderGoodsList.size() >= 2 ? "合并订单共" + orderParam.getCalcParam().getCount()
                        + "件商品" : orderGoodsList.get(0).get("name").toString());
                payParam.setOpenid(user.getOpenId());
                payParam.setNotifyUrl(paymentUtils.getNotifyUrlMap(baseConfig.get("website_url")).get(trailVo.getPayWay()));
                payParam.setReturnUrl(baseConfig.get("h5_domain") + "/#/pages/order/order");
                payParam.setCertPath(uploadPath);

                Map<String, Object> orderParamData = new HashMap<>();
                orderParamData.put("orderParam", payByPlatform.doPay(payProvider, trailVo.getPlatform(), payParam, trailVo.getPayWay()));
                orderParamData.put("orderNo", orderParam.getOrderNo());
                return orderParamData;
            }
        } catch (Exception e) {
            log.error("创建订单失败了, {}", e.getMessage());
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 创建订单
     * @param trailVo OrderTrailRequestVo
     * @param userId Integer
     * @return OrderCreateReturnVo
     */
    private OrderCreateReturnVo dealCreateOrder(OrderTrailRequestVo trailVo, Integer userId) {

        try {

            // 1. 准备商品信息
            HashSet<Integer> goodsIds = new HashSet<>();
            Map<String, Integer> goods2Num = new HashMap<>();
            
            for (OrderTrailRequestVo.GoodsItem goodsItem : trailVo.getGoods()) {
                String gKey = goodsItem.getGoodsId() + "_" + (goodsItem.getRuleId() != null ? goodsItem.getRuleId() : 0);
                goods2Num.put(gKey, goodsItem.getNum());
                goodsIds.add(goodsItem.getGoodsId());
            }

            // 查询商品信息
            QueryWrapper<Goods> goodsQueryWrapper = new QueryWrapper<>();
            goodsQueryWrapper.in("id", goodsIds)
                    .eq("is_show", 1)
                    .eq("is_del", 2);
            List<Goods> goodsList = goodsMapper.selectList(goodsQueryWrapper);

            if (CollectionUtils.isEmpty(goodsList)) {
                throw new BusinessException("购买的商品已下架或被删除无法购买");
            }

            Integer goodsType = 0;
            Map<Integer, Goods> goodsId2Info = new HashMap<>();
            for (Goods goods : goodsList) {
                goodsType = goods.getType();
                goodsId2Info.put(goods.getId(), goods);
            }

            // 检查收货地址
            if (goodsType == 1 && (trailVo.getAddressId() == null || trailVo.getAddressId() == 0)) {
                throw new BusinessException("请选择收货地址");
            }

            // 2. 准备订单商品信息
            Map<String, Map<String, Object>> orderGoodsList = new HashMap<>();
            String labels = ""; // 关联的用户标签
            
            for (OrderTrailRequestVo.GoodsItem goodsItem : trailVo.getGoods()) {
                Goods goodsInfo = goodsId2Info.get(goodsItem.getGoodsId());
                String name = goodsInfo.getName();
                String rule;
                String logo;
                BigDecimal price;
                Integer stock;
                
                if (goodsInfo.getSpec() == 1) {
                    // 单规格商品
                    price = goodsInfo.getPrice();
                    stock = goodsInfo.getStock();
                    rule = "";
                    List<GoodsImageItemVo> imageList = JSONUtil.toList(goodsInfo.getSliderImage(), GoodsImageItemVo.class);
                    logo = JSONUtil.toJsonStr(imageList.get(0));
                } else {
                    // 多规格商品
                    QueryWrapper<GoodsRuleExtend> ruleQueryWrapper = new QueryWrapper<>();
                    ruleQueryWrapper.eq("goods_id", goodsItem.getGoodsId())
                            .eq("id", goodsItem.getRuleId());
                    GoodsRuleExtend goodsRuleInfo = goodsRuleExtendMapper.selectOne(ruleQueryWrapper);
                    
                    if (goodsRuleInfo == null) {
                        throw new BusinessException("商品规格信息错误");
                    }
                    
                    stock = goodsRuleInfo.getStock();
                    rule = goodsRuleInfo.getSku();
                    logo = goodsRuleInfo.getImage();
                    price = goodsRuleInfo.getPrice();
                }

                if (stock < 0) {
                    throw new BusinessException(goodsInfo.getName() + "已经售罄");
                }

                // 库存小于购买数量
                if (stock < goodsItem.getNum()) {
                    throw new BusinessException(goodsInfo.getName() + "库存不足");
                }

                String gKey = goodsItem.getGoodsId() + "_" + (goodsItem.getRuleId() != null ? goodsItem.getRuleId() : 0);
                Map<String, Object> goodsInfoMap = new HashMap<>();
                goodsInfoMap.put("rule", rule);
                goodsInfoMap.put("logo", logo);
                goodsInfoMap.put("name", name);
                goodsInfoMap.put("price", price);
                orderGoodsList.put(gKey, goodsInfoMap);
                
                if (goodsInfo.getUserLabel() != null) {
                    labels += goodsInfo.getUserLabel() + ",";
                }
            }

            // 3. 费用计算
            OrderTrailResponseVo calcParam = doTrial(trailVo);
            
            // 检查余额支付
            if ("balance".equals(trailVo.getPayWay())) {
                BigDecimal realPay = calcParam.getRealPay();
                BigDecimal userBalance = calcParam.getUserBalance();
                if (realPay.compareTo(userBalance) > 0) {
                    throw new BusinessException("您的余额不足以支付该订单，请更换其他支付方式");
                }
            }

            // 4. 生成订单号
            String payOrderNo = ToolUtils.generateOrderNo("P");
            String orderNo = ToolUtils.generateOrderNo("D");
            
            // 获取支付方式映射
            Map<String, Integer> payTypeMap = paymentUtils.getPayTypeMap();
            Integer payWay = payTypeMap.get(trailVo.getPayWay()) != null ? payTypeMap.get(trailVo.getPayWay()) : 1;

            // 5. 创建订单
            Order order = new Order();
            order.setPid(0);
            order.setType(trailVo.getOrderType());
            order.setOrderNo(orderNo);
            order.setPayOrderNo(payOrderNo);
            order.setUserId(userId);
            order.setTotalNum(calcParam.getCount());
            order.setPostage(calcParam.getPostage());
            order.setOrderPrice(calcParam.getTotalPrice());
            order.setPayWay(payWay);
            order.setPayPrice(calcParam.getRealPay());
            order.setPayPostage(calcParam.getPostage());
            order.setVipDiscount(calcParam.getVipDiscount());
            
            // 处理优惠券金额
            BigDecimal couponAmount = calcParam.getCoupon();
            order.setCouponAmount(couponAmount);
            
            order.setPayStatus(1);
            order.setStatus(2); // 已确认/待支付
            order.setSource(trailVo.getPlatform());
            order.setRemark(trailVo.getRemark());
            order.setCreateTime(LocalDateTime.now());
            
            orderMapper.insert(order);
            Integer orderId = order.getId();

            // 6. 记录支付记录
            OrderPayLog payLog = new OrderPayLog();
            payLog.setOrderId(orderId);
            payLog.setPayWay(payWay);
            payLog.setPayOrderNo(payOrderNo);
            payLog.setStatus(1);
            payLog.setCreateTime(LocalDateTime.now());
            orderPayLogMapper.insert(payLog);

            // 7. 处理用户收货地址表，实体商品
            if (goodsType == 1) {
                QueryWrapper<UserAddress> addressQueryWrapper = new QueryWrapper<>();
                addressQueryWrapper.eq("id", trailVo.getAddressId())
                        .eq("user_id", userId);
                UserAddress addressInfo = userAddressMapper.selectOne(addressQueryWrapper);
                
                if (addressInfo == null) {
                    throw new BusinessException("收货地址异常");
                }

                OrderAddress orderAddress = new OrderAddress();
                orderAddress.setOrderId(orderId);
                orderAddress.setUserId(userId);
                orderAddress.setAddressId(trailVo.getAddressId());
                orderAddress.setUserName(addressInfo.getRealName());
                orderAddress.setPhone(addressInfo.getPhone());
                orderAddress.setProvince(addressInfo.getProvince());
                orderAddress.setCity(addressInfo.getCity());
                orderAddress.setCounty(addressInfo.getCounty());
                orderAddress.setDetail(addressInfo.getDetail());
                orderAddress.setPostCode(addressInfo.getPostCode());
                orderAddress.setLongitude(addressInfo.getLongitude());
                orderAddress.setLatitude(addressInfo.getLatitude());
                orderAddress.setCreateTime(LocalDateTime.now());
                
                orderAddressMapper.insert(orderAddress);
            }

            // 8. 计算出各个子订单均摊的优惠券金额
            Map<String, BigDecimal> goods2Amount = new HashMap<>();
            if (couponAmount.compareTo(BigDecimal.ZERO) > 0) {
                goods2Amount = calcDivideCoupon(calcParam, orderGoodsList, goods2Num);
                
                // 标记优惠券已使用
                markCouponAsUsed(trailVo.getCoupon(), userId, orderId);
            }

            // 9. 计算出各个子订单均摊的会员优惠
            Map<String, BigDecimal> vip2Amount = new HashMap<>();
            BigDecimal vipDiscount = calcParam.getVipDiscount();
            if (vipDiscount.compareTo(BigDecimal.ZERO) > 0) {
                vip2Amount = calcDivideUserVip(calcParam, orderGoodsList, goods2Num);
            }

            // 10. 写入订单商品详情
            List<OrderDetail> orderDetailList = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : orderGoodsList.entrySet()) {
                String key = entry.getKey();
                Map<String, Object> vo = entry.getValue();
                
                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setOrderId(orderId);
                orderDetail.setGoodsId(Integer.valueOf(key.split("_")[0]));
                orderDetail.setGoodsName((String) vo.get("name"));
                orderDetail.setPrice((BigDecimal) vo.get("price"));
                orderDetail.setLogo((String) vo.get("logo"));
                orderDetail.setRuleId(Integer.valueOf(key.split("_")[1]));
                orderDetail.setRule((String) vo.get("rule"));
                orderDetail.setCartNum(goods2Num.get(key));
                orderDetail.setCouponAmount(goods2Amount.getOrDefault(key, BigDecimal.ZERO));
                orderDetail.setVipDiscount(vip2Amount.getOrDefault(key, BigDecimal.ZERO));
                orderDetail.setCreateTime(LocalDateTime.now());
                
                orderDetailList.add(orderDetail);
            }
            
            // 批量插入订单详情
            for (OrderDetail orderDetail : orderDetailList) {
                orderDetailMapper.insert(orderDetail);
            }

            // 11. 维护状态变更日志
            OrderStatusChange orderStatusChange = new OrderStatusChange();
            orderStatusChange.setOrderId(orderId);
            orderStatusChange.setOriginalStatus(1);
            orderStatusChange.setNewStatus(2);
            orderStatusChange.setMsg("订单创建");
            orderStatusChange.setCreateTime(LocalDateTime.now());
            orderStatusChangeMapper.insert(orderStatusChange);

            // 12. 用户标签维护
            if (!StrUtil.isEmpty(labels)) {
                linkUserLabel(labels, userId);
            }

            // 构建返回数据
            OrderCreateReturnVo result = new OrderCreateReturnVo();
            result.setOrderId(orderId);
            result.setPayOrderNo(payOrderNo);
            result.setOrderNo(orderNo);
            result.setCalcParam(calcParam);
            result.setOrderGoodsList(orderGoodsList);

            return result;

        } catch (Exception e) {
            throw new BusinessException("创建订单错误: " + e.getMessage());
        }
    }

    /**
     * 计算运费
     * @param goodsPostage 商品运费信息
     * @param addressId 地址ID
     * @return 运费
     */
    private BigDecimal calculatePostage(Map<Integer, Map<String, Object>> goodsPostage, Integer addressId) {
        try {
            BigDecimal totalPostage = BigDecimal.ZERO;
            Set<Integer> tplIds = new HashSet<>(); // 采用的运费模板
            Map<Integer, List<Map<String, Object>>> goods2Tpl = new HashMap<>(); // 商品id和模板id的映射
            
            // 整理运费信息
            for (Map.Entry<Integer, Map<String, Object>> entry : goodsPostage.entrySet()) {
                Integer goodsId = entry.getKey();
                Map<String, Object> postageInfo = entry.getValue();
                
                // 如果是固定邮费，则直接计算出邮费
                Integer freight = (Integer) postageInfo.get("freight");
                if (freight != null && freight == 1) {
                    BigDecimal postage = (BigDecimal) postageInfo.get("postage");
                    Integer num = (Integer) postageInfo.get("num");
                    totalPostage = totalPostage.add(postage.multiply(new BigDecimal(num)));
                } else {
                    Integer shippingTplId = (Integer) postageInfo.get("shipping_tpl_id");
                    if (shippingTplId != null) {
                        tplIds.add(shippingTplId);
                        if (!goods2Tpl.containsKey(shippingTplId)) {
                            goods2Tpl.put(shippingTplId, new ArrayList<>());
                        }
                        goods2Tpl.get(shippingTplId).add(postageInfo);
                    }
                }
            }
            
            if (tplIds.isEmpty()) {
                return totalPostage;
            }
            
            // 获取收货地址信息
            if (addressId == null || addressId == 0) {
                return BigDecimal.ZERO;
            }
            
            // 根据addressId查询用户地址
            UserAddress addressInfo = userAddressMapper.selectById(addressId);
            if (addressInfo == null) {
                return BigDecimal.ZERO;
            }
            
            // 获取省市ID
            String provinceName = addressInfo.getProvince();
            String cityName = addressInfo.getCity();
            
            if (provinceName == null || cityName == null) {
                return BigDecimal.ZERO;
            }
            
            // 根据省市名称查询省市ID
            QueryWrapper<SetCity> provinceQuery = new QueryWrapper<>();
            provinceQuery.eq("name", provinceName);
            SetCity provinceInfo = setCityMapper.selectOne(provinceQuery);
            
            QueryWrapper<SetCity> cityQuery = new QueryWrapper<>();
            cityQuery.eq("name", cityName);
            SetCity cityInfo = setCityMapper.selectOne(cityQuery);
            
            if (provinceInfo == null || cityInfo == null) {
                return BigDecimal.ZERO;
            }
            
            Integer provinceId = provinceInfo.getId();
            Integer cityId = cityInfo.getId();
            
            // 查询运费模板区域配置
            QueryWrapper<ShippingTemplatesRegion> shippingQuery = new QueryWrapper<>();
            shippingQuery.in("tpl_id", tplIds);
            List<ShippingTemplatesRegion> shippingList = shippingTemplatesRegionMapper.selectList(shippingQuery);
            
            if (CollectionUtils.isEmpty(shippingList)) {
                return BigDecimal.valueOf(-2); // 没有找到运费模板配置
            }
            
            // 按模板ID分组
            Map<Integer, List<ShippingTemplatesRegion>> tplGroup = new HashMap<>();
            for (ShippingTemplatesRegion item : shippingList) {
                if (!tplGroup.containsKey(item.getTplId())) {
                    tplGroup.put(item.getTplId(), new ArrayList<>());
                }
                tplGroup.get(item.getTplId()).add(item);
            }
            
            // 确定使用的模板
            // 运费模板选择逻辑：
            // 1. 优先级：省市指定 > 省份指定 > 全国通用
            // 2. 对于每个运费模板，先查找是否有针对收货省份和城市的特定运费
            // 3. 如果没有找到省市特定运费，则查找是否有针对省份的运费（城市ID为0）
            // 4. 如果也没有找到省份特定运费，则使用全国通用运费（省份ID和城市ID都为0）
            Map<Integer, ShippingTemplatesRegion> checkedTpl = new HashMap<>();
            for (Map.Entry<Integer, List<ShippingTemplatesRegion>> entry : tplGroup.entrySet()) {
                Integer tplId = entry.getKey();
                List<ShippingTemplatesRegion> regionList = entry.getValue();
                
                // 查找全国通用价格
                ShippingTemplatesRegion commonPrice = null;
                // 查找省市特定价格
                Map<Integer, Map<Integer, ShippingTemplatesRegion>> shippingMap = new HashMap<>();
                
                for (ShippingTemplatesRegion region : regionList) {
                    if (region.getProvinceId() == 0 && region.getCityId() == 0) {
                        commonPrice = region; // 全国通用价格
                    } else {
                        if (!shippingMap.containsKey(region.getProvinceId())) {
                            shippingMap.put(region.getProvinceId(), new HashMap<>());
                        }
                        shippingMap.get(region.getProvinceId()).put(region.getCityId(), region);
                    }
                }
                
                // 根据收件地址选择运费模板
                // 优先级：省市指定 > 省份指定 > 全国通用
                if (shippingMap.containsKey(provinceId)) {
                    Map<Integer, ShippingTemplatesRegion> cityMap = shippingMap.get(provinceId);
                    if (cityMap.containsKey(cityId)) {
                        // 1. 找到省市指定的运费
                        checkedTpl.put(tplId, cityMap.get(cityId));
                    } else if (cityMap.containsKey(0)) {
                        // 2. 找到省份指定的运费（城市ID为0）
                        checkedTpl.put(tplId, cityMap.get(0));
                    } else {
                        // 3. 使用全国通用运费
                        checkedTpl.put(tplId, commonPrice);
                    }
                } else {
                    // 4. 没有找到省份配置，使用全国通用运费
                    checkedTpl.put(tplId, commonPrice);
                }
            }
            
            if (checkedTpl.isEmpty()) {
                return BigDecimal.valueOf(-2);
            }
            
            // 计算最终运费
            totalPostage = totalPostage.add(calcPostageByType(checkedTpl, goods2Tpl));
            
            return totalPostage.setScale(2, RoundingMode.HALF_UP);
            
        } catch (Exception e) {
            log.error("计算运费异常: {}", e.getMessage());
            return BigDecimal.valueOf(-1); // 返回负数表示异常
        }
    }
    
    /**
     * 根据类型计算运费
     * 如一个订单里包含多个商品多个运费模板时，运费计算逻辑是：根据首费最高、增费最低的原则选择首费模板，其余的商品只计算增费。
     *
     * 首费模板选择逻辑：
     * 1. 比较所有运费模板的首费（firstPrice）
     * 2. 选择首费最高的模板作为首费模板
     * 3. 如果多个模板首费相同，则选择增费（continuePrice）最低的模板
     *
     * 总运费计算方式：
     * 总运费 = 首费模板的首费 + 所有模板的增费之和
     *
     * @param checkedTpl 选中的运费模板
     * @param goods2Tpl 商品与模板的映射
     * @return 运费
     */
    private BigDecimal calcPostageByType(Map<Integer, ShippingTemplatesRegion> checkedTpl,
                                        Map<Integer, List<Map<String, Object>>> goods2Tpl) {
        // 确定首费模板（首费最高、增费最低）
        // 首费模板选择逻辑：
        // 1. 比较所有运费模板的首费（firstPrice）
        // 2. 选择首费最高的模板作为首费模板
        // 3. 如果多个模板首费相同，则选择增费（continuePrice）最低的模板
        ShippingTemplatesRegion firstTpl = null;
        for (ShippingTemplatesRegion tpl : checkedTpl.values()) {
            if (firstTpl == null) {
                firstTpl = tpl;
            } else {
                if (tpl.getFirstPrice().compareTo(firstTpl.getFirstPrice()) > 0) {
                    // 首费更高，替换为首费模板
                    firstTpl = tpl;
                } else if (tpl.getFirstPrice().compareTo(firstTpl.getFirstPrice()) == 0 &&
                          tpl.getContinuePrice().compareTo(firstTpl.getContinuePrice()) < 0) {
                    // 首费相同，但增费更低，替换为首费模板
                    firstTpl = tpl;
                }
            }
        }
        
        // 将相同模板下的商品数据合并
        Map<Integer, Map<String, Object>> finalGoods2Tpl = new HashMap<>();
        for (Map.Entry<Integer, List<Map<String, Object>>> entry : goods2Tpl.entrySet()) {
            Integer tplId = entry.getKey();
            List<Map<String, Object>> goodsList = entry.getValue();
            
            Map<String, Object> mergedGoods = new HashMap<>();
            mergedGoods.put("num", 0);
            mergedGoods.put("weight", BigDecimal.ZERO);
            mergedGoods.put("volume", BigDecimal.ZERO);
            
            for (Map<String, Object> goods : goodsList) {
                mergedGoods.put("num", (Integer) mergedGoods.get("num") + (Integer) goods.get("num"));
                mergedGoods.put("weight", ((BigDecimal) mergedGoods.get("weight")).add((BigDecimal) goods.get("weight")));
                mergedGoods.put("volume", ((BigDecimal) mergedGoods.get("volume")).add((BigDecimal) goods.get("volume")));
            }
            
            finalGoods2Tpl.put(tplId, mergedGoods);
        }
        
        // 计算增费
        BigDecimal continuePrice = BigDecimal.ZERO;
        for (Map.Entry<Integer, Map<String, Object>> entry : finalGoods2Tpl.entrySet()) {
            Integer tplId = entry.getKey();
            Map<String, Object> item = entry.getValue();
            ShippingTemplatesRegion tpl = checkedTpl.get(tplId);
            
            if (tpl != null) {
                if (tpl.getType() == 1) {
                    // 按重量计算
                    continuePrice = continuePrice.add(calcContinuePrice(tpl, item, "weight"));
                } else if (tpl.getType() == 2) {
                    // 按件数计算
                    continuePrice = continuePrice.add(calcContinuePrice(tpl, item, "num"));
                } else if (tpl.getType() == 3) {
                    // 按体积计算
                    continuePrice = continuePrice.add(calcContinuePrice(tpl, item, "volume"));
                }
            }
        }
        
        // 检查firstTpl是否为null，避免NullPointerException
        if (firstTpl == null) {
            return BigDecimal.ZERO;
        }
        
        return firstTpl.getFirstPrice().add(continuePrice).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算续费
     *
     * 续费计算逻辑：
     * 1. 比较当前值（重量/件数/体积）与首件/首重量/首体积
     * 2. 如果当前值小于等于首值，则续费为0
     * 3. 如果当前值大于首值，则计算超出部分的续费
     * 4. 续费计算公式：续费 = 向上取整((当前值 - 首值) / 续值) × 续费价格
     *
     * @param tpl 运费模板
     * @param item 商品信息
     * @param type 计算类型（weight/num/volume）
     * @return 续费
     */
    private BigDecimal calcContinuePrice(ShippingTemplatesRegion tpl, Map<String, Object> item, String type) {
        BigDecimal continuePrice = BigDecimal.ZERO;
        BigDecimal currentValue;
        
        if ("weight".equals(type) || "volume".equals(type)) {
            currentValue = (BigDecimal) item.get(type);
        } else {
            currentValue = new BigDecimal((Integer) item.get(type));
        }
        
        // 检查首件/首重量/首体积是否为null或0，避免除数为0
        if (tpl.getFirst() == null || tpl.getFirst().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // 检查续件/续重量/续体积是否为null或0，避免除数为0
        if (tpl.getContinueNum() == null || tpl.getContinueNum().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (currentValue.compareTo(tpl.getFirst()) <= 0) {
            // 未超过首件/首重量/首体积，不计算续费
            continuePrice = BigDecimal.ZERO;
        } else {
            // 超过部分计算续费
            // 续费计算公式：续费 = 向上取整((当前值 - 首值) / 续值) × 续费价格
            BigDecimal exceedValue = currentValue.subtract(tpl.getFirst());
            BigDecimal continueUnits = exceedValue.divide(tpl.getContinueNum(), 0, RoundingMode.UP);
            continuePrice = continueUnits.multiply(tpl.getContinuePrice());
        }
        
        return continuePrice.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * 计算用户VIP优惠
     * @param payAmount 支付金额
     * @param userId 用户ID
     * @return VIP优惠金额
     */
    private BigDecimal calculateUserVip(BigDecimal payAmount, Integer userId) {

        try {
            // 查询用户等级配置
            Map<String, String> vipConf = configHelper.get("shop_user_level");
            if (vipConf == null || !"1".equals(vipConf.get("user_level_open"))) {
                return BigDecimal.ZERO;
            }
            
            // 查询用户信息
            User user = userMapper.selectById(userId);
            if (user == null || user.getVipLevel() == null || user.getVipLevel() == 0) {
                return BigDecimal.ZERO;
            }
            
            // 查询对应的折扣
            QueryWrapper<UserLevel> levelQueryWrapper = new QueryWrapper<>();
            levelQueryWrapper.eq("level", user.getVipLevel());
            UserLevel userLevel = userLevelMapper.selectOne(levelQueryWrapper);
            
            if (userLevel == null || userLevel.getDiscount() == null) {
                return BigDecimal.ZERO;
            }
            
            // 计算VIP优惠金额
            BigDecimal discountRate = userLevel.getDiscount().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

            return payAmount.subtract(payAmount.multiply(discountRate));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }


    /**
     * 计算优惠券均摊
     * @param calcParam 试算参数
     * @param orderGoodsList 订单商品列表
     * @param goods2Num 商品数量映射
     * @return 商品均摊优惠券金额
     */
    private Map<String, BigDecimal> calcDivideCoupon(OrderTrailResponseVo calcParam,
            Map<String, Map<String, Object>> orderGoodsList, Map<String, Integer> goods2Num) {
        
        Map<String, BigDecimal> goods2Amount = new HashMap<>();
        BigDecimal couponAmount = calcParam.getCoupon();
        BigDecimal totalPrice = calcParam.getTotalPrice();
        
        if (couponAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return goods2Amount;
        }
        
        // 根据优惠券类型进行分摊
        // 通用券：所有商品按金额比例分摊
        // 商品券：只有指定商品参与分摊
        
        Integer couponType = calcParam.getCouponType();
        List<Integer> couponGoodsIds = calcParam.getCouponGoodsIds();
        
        if (couponType == null || couponType == 0) {
            // 无优惠券，直接返回
            return goods2Amount;
        }
        
        // 通用券
        if (couponType == 1) {
            // 所有商品按金额比例分摊
            BigDecimal hasDivideAmount = BigDecimal.ZERO;
            int i = 0;
            int total = orderGoodsList.size();
            
            for (Map.Entry<String, Map<String, Object>> entry : orderGoodsList.entrySet()) {
                String key = entry.getKey();
                Map<String, Object> vo = entry.getValue();
                i++;
                
                BigDecimal goodsPrice = ((BigDecimal) vo.get("price")).multiply(new BigDecimal(goods2Num.get(key)));
                BigDecimal divideAmount;
                
                if (i == total) {
                    // 最后一个商品，防止精度问题
                    divideAmount = couponAmount.subtract(hasDivideAmount);
                } else {
                    divideAmount = goodsPrice.divide(totalPrice, 4, RoundingMode.HALF_UP)
                            .multiply(couponAmount).setScale(2, RoundingMode.HALF_UP);
                    hasDivideAmount = hasDivideAmount.add(divideAmount);
                }
                
                goods2Amount.put(key, divideAmount);
            }
        } else if (couponType == 2) {
            // 商品券：只有指定商品参与分摊
            if (CollectionUtils.isEmpty(couponGoodsIds)) {
                return goods2Amount;
            }
            
            // 计算指定商品的总金额
            BigDecimal validGoodsPrice = BigDecimal.ZERO;
            Map<String, BigDecimal> validGoodsPriceMap = new HashMap<>();
            
            for (Map.Entry<String, Map<String, Object>> entry : orderGoodsList.entrySet()) {
                String key = entry.getKey();
                Integer goodsId = Integer.valueOf(key.split("_")[0]);
                
                if (couponGoodsIds.contains(goodsId)) {
                    BigDecimal goodsPrice = ((BigDecimal) entry.getValue().get("price"))
                            .multiply(new BigDecimal(goods2Num.get(key)));
                    validGoodsPrice = validGoodsPrice.add(goodsPrice);
                    validGoodsPriceMap.put(key, goodsPrice);
                }
            }
            
            // 按指定商品金额比例分摊优惠券
            BigDecimal hasDivideAmount = BigDecimal.ZERO;
            int i = 0;
            int total = validGoodsPriceMap.size();
            
            for (Map.Entry<String, BigDecimal> entry : validGoodsPriceMap.entrySet()) {
                String key = entry.getKey();
                BigDecimal goodsPrice = entry.getValue();
                i++;
                
                BigDecimal divideAmount;
                
                if (i == total) {
                    // 最后一个商品，防止精度问题
                    divideAmount = couponAmount.subtract(hasDivideAmount);
                } else {
                    divideAmount = goodsPrice.divide(validGoodsPrice, 4, RoundingMode.HALF_UP)
                            .multiply(couponAmount).setScale(2, RoundingMode.HALF_UP);
                    hasDivideAmount = hasDivideAmount.add(divideAmount);
                }
                
                goods2Amount.put(key, divideAmount);
            }
        }
        
        return goods2Amount;
    }

    /**
     * 计算VIP均摊
     * @param calcParam 试算参数
     * @param orderGoodsList 订单商品列表
     * @param goods2Num 商品数量映射
     * @return 商品均摊VIP优惠金额
     */
    private Map<String, BigDecimal> calcDivideUserVip(OrderTrailResponseVo calcParam,
            Map<String, Map<String, Object>> orderGoodsList, Map<String, Integer> goods2Num) {
        
        Map<String, BigDecimal> vip2Amount = new HashMap<>();
        BigDecimal vipDiscount = calcParam.getVipDiscount();
        BigDecimal totalPrice = calcParam.getTotalPrice();
        
        if (vipDiscount.compareTo(BigDecimal.ZERO) <= 0) {
            return vip2Amount;
        }
        
        // 按商品金额比例分摊VIP优惠
        BigDecimal hasDivideAmount = BigDecimal.ZERO;
        int i = 0;
        int total = orderGoodsList.size();
        
        for (Map.Entry<String, Map<String, Object>> entry : orderGoodsList.entrySet()) {
            String key = entry.getKey();
            Map<String, Object> vo = entry.getValue();
            i++;
            
            BigDecimal goodsPrice = ((BigDecimal) vo.get("price")).multiply(new BigDecimal(goods2Num.get(key)));
            BigDecimal divideAmount;
            
            if (i == total) {
                // 最后一个商品，防止精度问题
                divideAmount = vipDiscount.subtract(hasDivideAmount);
            } else {
                divideAmount = goodsPrice.divide(totalPrice, 4, RoundingMode.HALF_UP)
                        .multiply(vipDiscount).setScale(2, RoundingMode.HALF_UP);
                hasDivideAmount = hasDivideAmount.add(divideAmount);
            }
            
            vip2Amount.put(key, divideAmount);
        }
        
        return vip2Amount;
    }

    /**
     * 用户标签维护
     * @param labels 标签字符串
     * @param userId 用户ID
     */
    private void linkUserLabel(String labels, Integer userId) {

        try {
            // 去除末尾的逗号并分割标签字符串
            String[] labelArr = labels.split(",");
            
            // 查询用户已有的标签关联
            QueryWrapper<UserLabelRelation> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.in("label_id", Arrays.asList(labelArr));
            List<UserLabelRelation> userLabels = userLabelRelationMapper.selectList(queryWrapper);
            
            // 获取已有的标签ID集合
            Set<Integer> hasLabels = new HashSet<>();
            for (UserLabelRelation labelRelation : userLabels) {
                hasLabels.add(labelRelation.getLabelId());
            }
            
            // 计算需要新增的标签
            List<UserLabelRelation> newLabelRelations = new ArrayList<>();
            for (String labelStr : labelArr) {
                Integer labelId = Integer.valueOf(labelStr.trim());
                if (!hasLabels.contains(labelId)) {
                    UserLabelRelation labelRelation = new UserLabelRelation();
                    labelRelation.setUserId(userId);
                    labelRelation.setLabelId(labelId);
                    labelRelation.setCreateTime(LocalDateTime.now());
                    newLabelRelations.add(labelRelation);
                }
            }
            
            // 批量插入新的标签关联
            if (!newLabelRelations.isEmpty()) {
                for (UserLabelRelation labelRelation : newLabelRelations) {
                    userLabelRelationMapper.insert(labelRelation);
                }
            }
        } catch (Exception e) {
            log.error("维护用户标签失败: {}", e.getMessage());
        }
    }

    /**
     * 直接完成订单
     * @param orderInfo 订单信息
     */
    private void completeOrder(Map<String, Object> orderInfo) {
        try {
            Integer orderId = (Integer) orderInfo.get("id");
            String payOrderNo = (String) orderInfo.get("pay_order_no");
            
            // 扣减商品库存、维护销量
            boolean stockNotEnough = dealStockAndSales(orderId);
            int status = 3; // 待发货
            if (stockNotEnough) {
                status = 9; // 库存不足
            }

            // 维护订单状态
            Order order = new Order();
            order.setId(orderId);
            order.setPayStatus(2); // 已支付
            order.setStatus(status);
            order.setThirdCode("");
            order.setReturnMsg("");
            order.setPayTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);

            // 更新支付日志
            QueryWrapper<OrderPayLog> payLogQuery = new QueryWrapper<>();
            payLogQuery.eq("order_id", orderId)
                      .eq("pay_order_no", payOrderNo);
            OrderPayLog payLog = new OrderPayLog();
            payLog.setStatus(2); // 已支付
            payLog.setUpdateTime(LocalDateTime.now());
            orderPayLogMapper.update(payLog, payLogQuery);

            // 记录状态变更日志
            OrderStatusChange statusChange = new OrderStatusChange();
            statusChange.setOrderId(orderId);
            statusChange.setOriginalStatus(2); // 待支付
            statusChange.setNewStatus(status);
            statusChange.setMsg("订单支付成功");
            statusChange.setCreateTime(LocalDateTime.now());
            orderStatusChangeMapper.insert(statusChange);

        } catch (Exception e) {
            log.error("完成订单失败: {}", e.getMessage());
            throw new BusinessException("完成订单失败: " + e.getMessage());
        }
    }

    /**
     * 处理库存和销量信息
     * @param orderId 订单ID
     * @return 库存是否不足
     */
    private boolean dealStockAndSales(Integer orderId) {
        boolean stockNotEnough = false;

        // 查询订单商品详情
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", orderId);
        List<OrderDetail> orderDetailList = orderDetailMapper.selectList(detailQuery);
        
        Map<Integer, Integer> goods2Num = new HashMap<>();
        Map<Integer, List<Integer>> goods2Rule = new HashMap<>();
        Map<Integer, Integer> rule2Num = new HashMap<>();
        
        for (OrderDetail detail : orderDetailList) {
            goods2Num.put(detail.getGoodsId(), detail.getCartNum());
            if (!goods2Rule.containsKey(detail.getGoodsId())) {
                goods2Rule.put(detail.getGoodsId(), new ArrayList<>());
            }
            goods2Rule.get(detail.getGoodsId()).add(detail.getRuleId());
            rule2Num.put(detail.getRuleId(), detail.getCartNum());
        }

        // 查询商品信息
        QueryWrapper<Goods> goodsQuery = new QueryWrapper<>();
        goodsQuery.in("id", goods2Num.keySet())
                 .select("id", "sales", "spec", "stock");
        List<Goods> goodsList = goodsMapper.selectList(goodsQuery);
        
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
                // 查询商品规格信息
                QueryWrapper<GoodsRuleExtend> ruleQuery = new QueryWrapper<>();
                ruleQuery.eq("goods_id", goods.getId())
                        .in("id", goods2Rule.get(goods.getId()))
                        .select("id", "goods_id", "stock", "sales");
                List<GoodsRuleExtend> goodsRuleList = goodsRuleExtendMapper.selectList(ruleQuery);
                
                int totalSale = 0;
                for (GoodsRuleExtend rule : goodsRuleList) {
                    totalSale += rule2Num.get(rule.getId());
                    
                    if (rule.getStock() < rule2Num.get(rule.getId())) {
                        stockNotEnough = true;
                        break;
                    } else {
                        // 更新规格库存和销量
                        GoodsRuleExtend updateRule = new GoodsRuleExtend();
                        updateRule.setId(rule.getId());
                        updateRule.setSales(rule.getSales() + rule2Num.get(rule.getId()));
                        updateRule.setStock(rule.getStock() - rule2Num.get(rule.getId()));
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

    /**
     * 获取订单信息
     * @param orderNo 订单号
     * @return OrderInfoVo
     */
    @Override
    public OrderInfoVo getOrderInfo(String orderNo) {
        if (StrUtil.isEmpty(orderNo)) {
            throw new BusinessException("订单号不能为空");
        }

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        queryWrapper.select("id", "order_no", "create_time", "pay_way", "pay_price", "pay_status");
        
        Order order = orderMapper.selectOne(queryWrapper);
        if (order == null) {
            throw new BusinessException("订单信息不存在");
        }

        OrderInfoVo orderInfoVo = new OrderInfoVo();
        orderInfoVo.setId(order.getId());
        orderInfoVo.setOrderNo(order.getOrderNo());
        orderInfoVo.setCreateTime(order.getCreateTime());
        orderInfoVo.setPayWay(order.getPayWay());
        orderInfoVo.setPayPrice(order.getPayPrice());
        orderInfoVo.setPayStatus(order.getPayStatus());

        return orderInfoVo;
    }

    /**
     * 获取支付配置
     * @return PayConfigVo
     */
    @Override
    public PayConfigVo getPayConf() {

        PayConfigVo configVo = new PayConfigVo();

        Map<String, Object> payWayMap = configHelper.getPayWay();
        configVo.setConfig(payWayMap.get("payWayMap"));

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo != null) {
            User userData = userMapper.selectById(userInfo.getId());
            configVo.setBalance(userData.getBalance());
        } else {
            configVo.setBalance(BigDecimal.ZERO);
        }

        return configVo;
    }

    /**
     * 计算优惠券折扣金额
     * @param trailVo 试算参数
     * @param totalPrice 总价格
     * @param goods2Price 每种商品的价格
     * @param userId 用户ID
     * @return CouponCalcResultVo
     */
    private CouponCalcResultVo calculateCoupon(OrderTrailRequestVo trailVo, BigDecimal totalPrice,
                                          Map<Integer, BigDecimal> goods2Price, Integer userId) {
        
        CouponCalcResultVo result = new CouponCalcResultVo();
        result.setCouponAmount(BigDecimal.ZERO);
        result.setType(0); // 默认无券
        result.setGoodsId(new ArrayList<>());
        
        // 检查是否传入了优惠券码
        if (StrUtil.isEmpty(trailVo.getCoupon()) || trailVo.getCoupon().equals("0")) {
            return result;
        }
        
        // 2:拼团订单 3:秒杀订单 4:砍价订单 不参与优惠券
        if (trailVo.getOrderType() != null && trailVo.getOrderType() != 1) {
            return result;
        }
        
        try {
            // 校验优惠券的合法性
            LambdaQueryWrapper<CouponReceiveLog> couponReceiveWrapper = new LambdaQueryWrapper<>();
            couponReceiveWrapper.eq(CouponReceiveLog::getCode, trailVo.getCoupon())
                    .eq(CouponReceiveLog::getUserId, userId)
                    .eq(CouponReceiveLog::getStatus, 1); // 1:未使用
            
            CouponReceiveLog myCouponInfo = couponReceiveLogMapper.selectOne(couponReceiveWrapper);
            
            if (myCouponInfo == null) {
                return result;
            }
            
            // 已过期
            if (myCouponInfo.getEndTime().isBefore(LocalDateTime.now())) {
                // 更新为已过期状态
                CouponReceiveLog updateLog = new CouponReceiveLog();
                updateLog.setId(myCouponInfo.getId());
                updateLog.setStatus(3); // 3:已过期
                updateLog.setUpdateTime(LocalDateTime.now());
                couponReceiveLogMapper.updateById(updateLog);
                
                return result;
            }
            
            // 查询该优惠券的具体数据
            Coupon couponInfo = couponMapper.selectById(myCouponInfo.getCouponId());
            if (couponInfo == null) {
                return result;
            }
            
            result.setType(couponInfo.getJoinGoods()); // 1:通用券 2:商品券
            
            // 获取优惠券关联的商品
            List<Integer> couponGoodsIds = new ArrayList<>();
            if (couponInfo.getJoinGoods() == 2) { // 商品券
                LambdaQueryWrapper<CouponGoods> couponGoodsWrapper = new LambdaQueryWrapper<>();
                couponGoodsWrapper.eq(CouponGoods::getCouponId, couponInfo.getId());
                List<CouponGoods> couponGoodsList = couponGoodsMapper.selectList(couponGoodsWrapper);
                
                for (CouponGoods cg : couponGoodsList) {
                    couponGoodsIds.add(cg.getGoodsId());
                }
            }
            
            // 获取订单中的商品ID
            List<Integer> orderGoodsIds = new ArrayList<>();
            for (OrderTrailRequestVo.GoodsItem goods : trailVo.getGoods()) {
                orderGoodsIds.add(goods.getGoodsId());
            }
            
            // 该券是否限制商品
            List<Integer> validGoods = new ArrayList<>();
            if (couponInfo.getJoinGoods() == 2) { // 商品券
                for (Integer orderGoodsId : orderGoodsIds) {
                    if (couponGoodsIds.contains(orderGoodsId)) {
                        validGoods.add(orderGoodsId);
                    }
                }
                result.setGoodsId(validGoods);
                
                // 如果满足商品券条件，再去看门槛是否满足
                if (couponInfo.getIsThreshold() != null && couponInfo.getIsThreshold() == 1) {
                    boolean canUse = false;
                    for (Integer goodsId : validGoods) {
                        if (goods2Price.containsKey(goodsId) &&
                            goods2Price.get(goodsId).compareTo(couponInfo.getThresholdAmount()) > 0) {
                            canUse = true;
                            break;
                        }
                    }
                    
                    // 如果均不满足门槛的话
                    if (!canUse) {
                        return result;
                    }
                }
            }
            
            // 是否满足使用门槛，判断金额的问题
            if (couponInfo.getIsThreshold() != null && couponInfo.getIsThreshold() == 1 &&
                couponInfo.getThresholdAmount().compareTo(totalPrice) > 0) {
                return result;
            }
            
            // 开始计算优惠券扣减金额
            BigDecimal couponAmount = BigDecimal.ZERO;
            if (couponInfo.getType() != null && couponInfo.getType() == 1) {
                // 满减券
                couponAmount = couponInfo.getAmount(); // 抵扣金额
            } else if (couponInfo.getType() != null && couponInfo.getType() == 2) {
                // 折扣券
                BigDecimal discount = totalPrice.subtract(totalPrice.multiply(couponInfo.getDiscount()));
                if (couponInfo.getMaxDiscountAmount() != null &&
                    couponInfo.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0 &&
                    discount.compareTo(couponInfo.getMaxDiscountAmount()) > 0) {
                    couponAmount = couponInfo.getMaxDiscountAmount(); // 超过最大限额，则为最大限额
                } else {
                    couponAmount = discount;
                }
            }
            
            result.setCouponAmount(couponAmount);
            return result;
            
        } catch (Exception e) {
            log.error("计算优惠券异常: {}", e.getMessage());
            return result;
        }
    }

    /**
     * 标记优惠券已使用
     * @param couponCode 优惠券码
     * @param userId 用户ID
     * @param orderId 订单ID
     */
    private void markCouponAsUsed(String couponCode, Integer userId, Integer orderId) {
        try {
            if (StrUtil.isEmpty(couponCode) || "0".equals(couponCode)) {
                return;
            }

            // 查询用户优惠券记录
            LambdaQueryWrapper<CouponReceiveLog> couponReceiveWrapper = new LambdaQueryWrapper<>();
            couponReceiveWrapper.eq(CouponReceiveLog::getCode, couponCode)
                    .eq(CouponReceiveLog::getUserId, userId)
                    .eq(CouponReceiveLog::getStatus, 1); // 1:未使用

            CouponReceiveLog myCouponInfo = couponReceiveLogMapper.selectOne(couponReceiveWrapper);

            if (myCouponInfo != null) {
                // 更新优惠券使用状态
                CouponReceiveLog updateLog = new CouponReceiveLog();
                updateLog.setId(myCouponInfo.getId());
                updateLog.setOrderId(orderId);
                updateLog.setStatus(2); // 2:已使用
                updateLog.setUsedTime(LocalDateTime.now());
                updateLog.setUpdateTime(LocalDateTime.now());
                couponReceiveLogMapper.updateById(updateLog);

                // 累计优惠券使用次数
                Coupon coupon = couponMapper.selectById(myCouponInfo.getCouponId());
                if (coupon != null) {
                    Coupon updateCoupon = new Coupon();
                    updateCoupon.setId(coupon.getId());
                    updateCoupon.setUsedNum(coupon.getUsedNum() != null ? coupon.getUsedNum() + 1 : 1);
                    couponMapper.updateById(updateCoupon);
                }
            }
        } catch (Exception e) {
            log.error("标记优惠券已使用失败: {}", e.getMessage());
        }
    }
}