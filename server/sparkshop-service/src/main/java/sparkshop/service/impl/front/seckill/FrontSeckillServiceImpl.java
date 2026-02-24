// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.seckill;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.IpUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsContent;
import sparkshop.service.entity.order.*;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillActivityGoods;
import sparkshop.service.entity.seckill.SeckillOrder;
import sparkshop.service.entity.seckill.SeckillTime;
import sparkshop.service.entity.user.User;
import sparkshop.service.entity.user.UserAddress;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.helper.PaymentUtils;
import sparkshop.service.extend.payment.PayByPlatform;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.intefaces.front.seckill.IFrontSeckillService;
import sparkshop.service.mapper.goods.GoodsContentMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.order.*;
import sparkshop.service.mapper.seckill.SeckillActivityGoodsMapper;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillOrderMapper;
import sparkshop.service.mapper.seckill.SeckillTimeMapper;
import sparkshop.service.mapper.user.UserAddressMapper;
import sparkshop.service.mapper.user.UserMapper;
import sparkshop.service.vo.front.index.SeckillDetailVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoRequestVo;
import sparkshop.service.vo.front.seckill.SeckillGoodsInfoVo;
import sparkshop.service.vo.front.seckill.SeckillListRequestVo;
import sparkshop.service.vo.front.seckill.SeckillListVo;
import sparkshop.service.vo.front.seckill.SeckillOrderCreateResultVo;
import sparkshop.service.vo.front.seckill.SeckillTrailRequestVo;
import sparkshop.service.vo.front.seckill.SeckillTrailVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.admin.seckill.SeckillLimitVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j

@Service
public class FrontSeckillServiceImpl implements IFrontSeckillService {

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Autowired
    private SeckillActivityGoodsMapper seckillActivityGoodsMapper;

    @Autowired
    private GoodsContentMapper goodsContentMapper;

    @Autowired
    private SeckillTimeMapper seckillTimeMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private UserMapper userMapper;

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
    private OrderOverdueMapper orderOverdueMapper;

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    @Autowired
    private PayByPlatform payByPlatform;

    @Autowired
    private PaymentUtils paymentUtils;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 获取秒杀商品详情
     * @param id 秒杀活动ID
     * @return SeckillDetailVo
     */
    @Override
    public SeckillDetailVo getSeckillDetail(Integer id) {
        // 检测秒杀参数的合法性
        SeckillActivity seckillInfo = checkSeckill(id);
        
        // 获取规格信息
        List<SeckillActivityGoods> ruleInfoList = seckillActivityGoodsMapper.selectList(
            Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getGoodsId, seckillInfo.getGoodsId())
                .eq(SeckillActivityGoods::getActivityId, id)
                .ge(SeckillActivityGoods::getStock, 0)
                .orderByAsc(SeckillActivityGoods::getId)
        );
        
        // 转换为VO
        List<SeckillDetailVo.SeckillGoodsRuleVo> goodsRuleMap = BeanUtil.copyToList(
            ruleInfoList, SeckillDetailVo.SeckillGoodsRuleVo.class);

        // 处理图片
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        goodsRuleMap.forEach(goodsRule -> {
            goodsRule.setImage(imagesHelper.getGoodsLogoStr(goodsRule.getImage(), storeDomain));
        });
        
        // 获取商品详情
        GoodsContent goodsContent = goodsContentMapper.selectOne(
            Wrappers.<GoodsContent>lambdaQuery()
                .eq(GoodsContent::getGoodsId, seckillInfo.getGoodsId())
        );
        
        // 构建返回对象
        SeckillDetailVo result = new SeckillDetailVo();
        result.setContent(goodsContent != null ? goodsContent.getContent() : "");
        result.setGoodsRuleMap(goodsRuleMap);
        
        // 设置活动信息
        SeckillDetailVo.ActivityVo activityVo = new SeckillDetailVo.ActivityVo();
        activityVo.setGoodsId(seckillInfo.getGoodsId());
        activityVo.setStock(seckillInfo.getStock());
        activityVo.setSales(seckillInfo.getSales());
        activityVo.setSpec(seckillInfo.getGoodsRule());
        activityVo.setName(seckillInfo.getName());
        activityVo.setOnceBuyNum(seckillInfo.getOnceBuyNum());
        result.setActivity(activityVo);
        
        // 设置商品规格
        SeckillDetailVo.GoodsRuleVo goodsRuleVo = new SeckillDetailVo.GoodsRuleVo();
        if (seckillInfo.getSeckillGoodsRule() != null && !seckillInfo.getSeckillGoodsRule().isEmpty()) {
            try {
                List<SeckillDetailVo.RuleItemVo> ruleList = JSONUtil.toList(
                    seckillInfo.getSeckillGoodsRule(), SeckillDetailVo.RuleItemVo.class);
                goodsRuleVo.setRule(ruleList);
            } catch (Exception e) {
                goodsRuleVo.setRule(new ArrayList<>());
            }
        } else {
            goodsRuleVo.setRule(new ArrayList<>());
        }
        result.setGoodsRule(goodsRuleVo);
        
        return result;
    }

    /**
     * 检测秒杀参数的合法性
     * @param id 秒杀活动ID
     * @return SeckillActivity
     */
    private SeckillActivity checkSeckill(Integer id) {
        // 查询秒杀活动信息
        SeckillActivity seckillActivity = seckillActivityMapper.selectById(id);
        if (seckillActivity == null) {
            throw new BusinessException("秒杀活动不存在");
        }
        
        // 检查活动状态
        if (seckillActivity.getIsOpen() != 1) {
            throw new BusinessException("秒杀活动未开启");
        }
        
        // 检查活动时间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(seckillActivity.getStartTime())) {
            throw new BusinessException("秒杀活动尚未开始");
        }
        
        if (now.isAfter(seckillActivity.getEndTime())) {
            throw new BusinessException("秒杀活动已结束");
        }
        
        // 检查活动时间段
        SeckillTime seckillTime = seckillTimeMapper.selectById(seckillActivity.getSeckillTimeId());
        if (seckillTime == null || seckillTime.getStatus() != 1) {
            throw new BusinessException("秒杀时间段无效");
        }
        
        // 检查当前时间是否在秒杀时间段内
        int currentHour = now.getHour();
        int startHour = seckillTime.getStartHour();
        int continueHour = seckillTime.getContinueHour();
        
        boolean isInTimeSlot = false;
        for (int i = 0; i < continueHour; i++) {
            if (currentHour == (startHour + i) % 24) {
                isInTimeSlot = true;
                break;
            }
        }
        
        if (!isInTimeSlot) {
            throw new BusinessException("当前时间不在秒杀时间段内");
        }
        
        return seckillActivity;
    }

    /**
     * 获取秒杀商品信息
     * @param requestVo 请求参数
     * @return SeckillGoodsInfoVo
     */
    @Override
    public SeckillGoodsInfoVo getGoodsInfo(SeckillGoodsInfoRequestVo requestVo) {
        // 获取第一个订单数据
        SeckillGoodsInfoRequestVo.OrderDataVo orderData = requestVo.getOrderData().get(0);
        
        // 检查秒杀活动
        SeckillActivity seckillActivity = checkSeckill(orderData.getId());
        
        // 查询秒杀商品信息
        List<SeckillActivityGoods> goodsList = seckillActivityGoodsMapper.selectList(
            Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getActivityId, orderData.getId())
                .eq(orderData.getRule() != null && !orderData.getRule().isEmpty(),
                    SeckillActivityGoods::getSku, orderData.getRule())
                .select(SeckillActivityGoods::getGoodsId, SeckillActivityGoods::getImage,
                       SeckillActivityGoods::getSku, SeckillActivityGoods::getSeckillPrice)
        );
        
        // 转换为返回VO
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        List<SeckillGoodsInfoVo.SeckillGoodsVo> resultList = new ArrayList<>();
        for (SeckillActivityGoods goods : goodsList) {
            SeckillGoodsInfoVo.SeckillGoodsVo goodsVo = new SeckillGoodsInfoVo.SeckillGoodsVo();
            Goods goodsInfo = goodsMapper.selectById(goods.getGoodsId());
            goodsVo.setType(goodsInfo.getType());
            goodsVo.setImage(imagesHelper.getGoodsLogoStr(goods.getImage(), storeDomain));
            goodsVo.setSku(goods.getSku());
            goodsVo.setPrice(goods.getSeckillPrice());
            goodsVo.setName(seckillActivity.getName());
            goodsVo.setNum(orderData.getNum());
            resultList.add(goodsVo);
        }
        
        // 获取支付配置
        Map<String, Object> payWayConfig = configHelper.getPayWay();
        
        // 构建返回结果
        SeckillGoodsInfoVo result = new SeckillGoodsInfoVo();
        result.setPayWayMap(payWayConfig.get("payWayMap"));
        result.setPayWay((String) payWayConfig.get("payWay"));
        result.setGoodsList(resultList);
        
        return result;
    }

    /**
     * 秒杀订单试算
     * @param requestVo 请求参数
     * @return SeckillTrailVo
     */
    @Override
    public SeckillTrailVo trail(SeckillTrailRequestVo requestVo) {
        // 获取第一个商品信息
        SeckillTrailRequestVo.GoodsVo goodsInfo = requestVo.getGoods().get(0);
        
        // 查询秒杀商品信息
        SeckillActivityGoods seckillGoods = seckillActivityGoodsMapper.selectOne(
            Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getActivityId, goodsInfo.getId())
                .eq(goodsInfo.getRule() != null && !goodsInfo.getRule().isEmpty(),
                    SeckillActivityGoods::getSku, goodsInfo.getRule())
                .select(SeckillActivityGoods::getGoodsId, SeckillActivityGoods::getImage,
                       SeckillActivityGoods::getSku, SeckillActivityGoods::getSeckillPrice)
        );
        
        if (seckillGoods == null) {
            throw new BusinessException("秒杀商品信息不存在");
        }
        
        // 计算总价
        BigDecimal totalPrice = seckillGoods.getSeckillPrice().multiply(new BigDecimal(goodsInfo.getNum()));
        // 邮费（秒杀商品邮费为0）
        BigDecimal postage = BigDecimal.ZERO;
        // 实付金额
        BigDecimal realPay = totalPrice.add(postage);
        
        // 获取当前登录用户信息
        UserSimpleDataVo currentUser = frontUserHelper.getUserInfo();
        // 查询用户余额
        User user = userMapper.selectById(currentUser.getId());
        if (user == null) {
            throw new BusinessException("用户信息不存在");
        }
        
        BigDecimal userBalance = user.getBalance();
        BigDecimal price = seckillGoods.getSeckillPrice();
        
        // 构建返回结果
        SeckillTrailVo result = new SeckillTrailVo();
        result.setTotalPrice(totalPrice);
        result.setPostage(postage);
        result.setRealPay(realPay);
        result.setUserBalance(userBalance);
        result.setPrice(price);
        
        return result;
    }

    /**
     * 创建秒杀订单
     * @param requestVo 请求参数
     * @return Object
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object createOrder(SeckillTrailRequestVo requestVo) {
        // 获取商品信息
        SeckillTrailRequestVo.GoodsVo orderData = requestVo.getGoods().get(0);
        
        // 获取当前登录用户
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        Integer userId = userInfo.getId();
        // 设置平台信息
        requestVo.setPlatform(StrUtil.isEmpty(IpUtils.getPlatform()) ? "pc" : IpUtils.getPlatform());
        
        // 前置检查
        preCheck(orderData, userInfo);
        
        // 获取秒杀活动信息
        SeckillActivity seckillActivity = seckillActivityMapper.selectById(orderData.getId());
        if (seckillActivity == null) {
            throw new BusinessException("活动信息异常");
        }
        
        // 获取秒杀商品信息
        LambdaQueryWrapper<SeckillActivityGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SeckillActivityGoods::getActivityId, orderData.getId());
        queryWrapper.eq(SeckillActivityGoods::getGoodsId, seckillActivity.getGoodsId());

        if (!StrUtil.isEmpty(orderData.getRule())) {
            queryWrapper.eq(SeckillActivityGoods::getSku, orderData.getRule());
        }
        queryWrapper.select(SeckillActivityGoods::getGoodsId, SeckillActivityGoods::getImage,
                        SeckillActivityGoods::getSeckillPrice);

        SeckillActivityGoods seckillGoods = seckillActivityGoodsMapper.selectOne(queryWrapper);
        
        if (seckillGoods == null) {
            throw new BusinessException("活动商品异常");
        }
        
        // 设置秒杀活动信息
        seckillActivity.setPic(seckillGoods.getImage());
        seckillActivity.setSeckillPrice(seckillGoods.getSeckillPrice());
        
        try {
            // 执行创建订单
            SeckillOrderCreateResultVo orderResult = dealCreateOrder(requestVo, orderData, seckillActivity, userId);
            
            // 无需实际支付的
            if (orderResult.getCalcParam().getRealPay().compareTo(BigDecimal.ZERO) <= 0) {
                completeOrder(orderResult.getOrderId(), orderResult.getPayOrderNo(),
                           orderData.getId(), orderData.getRule(), orderData.getNum());
                
                return "241039";
            }
            
            // 发起支付
            Map<String, String> baseConfig = configHelper.get("base");
            IPaymentService payProvider = paymentServiceFactory.getPaymentService(
                paymentUtils.getPayTypeMap().get(requestVo.getPayWay()));
            
            PaymentCreateRequest payParam = new PaymentCreateRequest();
            payParam.setOutTradeNo(orderResult.getPayOrderNo());
            payParam.setClientIp(IpUtils.getIpAddress());
            payParam.setTotalAmount(orderResult.getCalcParam().getRealPay());
            payParam.setSubject(seckillActivity.getName());
            payParam.setOpenid(userMapper.selectById(userId).getOpenId());
            payParam.setNotifyUrl(paymentUtils.getNotifyUrlMap(baseConfig.get("website_url")).get(requestVo.getPayWay()));
            payParam.setReturnUrl(baseConfig.get("h5_domain") + "/#/pages/order/order");
            payParam.setCertPath(uploadPath);

            Map<String, Object> orderParamData = new HashMap<>();
            orderParamData.put("orderParam", payByPlatform.doPay(payProvider, requestVo.getPlatform(), payParam, requestVo.getPayWay()));
            orderParamData.put("orderNo", orderResult.getOrderNo());
            return orderParamData;
            
        } catch (Exception e) {
            log.error("创建秒杀订单失败: {}", e.getMessage());
            // 还原Redis库存
            restoreRedisStock(orderData.getId(), orderData.getRule(), orderData.getNum());
            throw new BusinessException("系统错误: " + e.getMessage());
        }
    }
    
    /**
     * 前置检查
     * @param orderData 订单数据
     * @param userInfo 用户信息
     */
    private void preCheck(SeckillTrailRequestVo.GoodsVo orderData, UserSimpleDataVo userInfo) {
        // 检查秒杀活动
        checkSeckill(orderData.getId());
        
        // 检查购买数量
        if (orderData.getNum() <= 0) {
            throw new BusinessException("购买数量有误");
        }
        
        // 获取Redis中的限制信息
        String limitKey = "seckill_limit:" + orderData.getId();
        String limitInfoStr = (String) redisTemplate.opsForValue().get(limitKey);
        if (limitInfoStr == null) {
            throw new BusinessException("秒杀活动限制信息不存在");
        }
        
        // 解析限制信息
        SeckillLimitVo limitInfo;
        try {
            limitInfo = JSONUtil.toBean(limitInfoStr, SeckillLimitVo.class);
        } catch (Exception e) {
            throw new BusinessException("秒杀活动限制信息格式错误");
        }
        
        // 检查用户购买数量限制
        checkUserPurchaseLimit(orderData.getId(), userInfo.getId(), limitInfo.getTotalBuyNum());
        
        // 检查活动时间
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime startTime = LocalDateTime.parse(limitInfo.getStartTime(), formatter);
        LocalDateTime endTime = LocalDateTime.parse(limitInfo.getEndTime(), formatter);
        
        if (now.isBefore(startTime)) {
            throw new BusinessException("活动尚未开始");
        }
        
        if (now.isAfter(endTime)) {
            throw new BusinessException("活动已经结束");
        }
        
        // 检查当前时间是否在秒杀时间段内
        int currentHour = now.getHour();
        if (!limitInfo.getStartHour().contains(currentHour)) {
            throw new BusinessException("活动尚未开始");
        }
        
        // 检查单次购买数量
        if (orderData.getNum() > limitInfo.getOnceBuyNum()) {
            throw new BusinessException("每人单次限购" + limitInfo.getOnceBuyNum());
        }
        
        // 扣除Redis库存
        deductRedisStock(orderData.getId(), orderData.getRule(), orderData.getNum());
    }
    
    /**
     * 检查用户购买数量限制
     * @param seckillId 秒杀活动ID
     * @param userId 用户ID
     * @param totalBuyNum 累计限购数量
     */
    private void checkUserPurchaseLimit(Integer seckillId, Integer userId, Integer totalBuyNum) {
        // 查询用户过往买过的该秒杀商品
        List<SeckillOrder> seckillOrders = seckillOrderMapper.selectList(
            Wrappers.<SeckillOrder>lambdaQuery()
                .eq(SeckillOrder::getSeckillId, seckillId)
                .eq(SeckillOrder::getUserId, userId)
                .select(SeckillOrder::getOrderId)
        );
        
        int buyNum = 0;
        if (!seckillOrders.isEmpty()) {
            List<Integer> orderIds = new ArrayList<>();
            for (SeckillOrder order : seckillOrders) {
                orderIds.add(order.getOrderId());
            }

            Long count = orderMapper.selectCount(
                Wrappers.<Order>lambdaQuery()
                        .in(Order::getId, orderIds)
                        .eq(Order::getPayStatus, 2)
            );
            buyNum = count.intValue();
        }
        
        if (buyNum >= totalBuyNum) {
            throw new BusinessException("每人累计限购" + totalBuyNum + ",无法再次购买。");
        }
    }
    
    /**
     * 扣除Redis库存
     * @param seckillId 秒杀活动ID
     * @param sku 商品SKU
     * @param num 购买数量
     */
    private void deductRedisStock(Integer seckillId, String sku, Integer num) {
        // 根据sku是否为空判断是单规格还是多规格商品
        String seckillKey;
        if (StrUtil.isEmpty(sku)) {
            // 单规格商品，key格式为 "seckill:seckillId"
            seckillKey = "seckill:" + seckillId;
        } else {
            // 多规格商品，key格式为 "seckill:seckillId:sku"
            seckillKey = "seckill:" + seckillId + ":" + sku;
        }
        
        // 添加调试信息
        log.info("开始扣除Redis库存，key: {}, 数量: {}", seckillKey, num);
        
        // 使用Redis原生命令，避免Lua脚本的复杂性
        try {
            // 先获取当前库存
            Object stockObj = redisTemplate.opsForValue().get(seckillKey);
            log.info("Redis中key: {} 的当前值: {}", seckillKey, stockObj);
            
            if (stockObj == null) {
                throw new BusinessException("秒杀商品库存信息不存在，请稍后重试");
            }
            
            int stock;
            if (stockObj instanceof String) {
                stock = Integer.parseInt((String) stockObj);
            } else if (stockObj instanceof Integer) {
                stock = (Integer) stockObj;
            } else if (stockObj instanceof Long) {
                stock = ((Long) stockObj).intValue();
            } else {
                throw new BusinessException("秒杀商品库存信息格式异常，请稍后重试");
            }
            if (stock == 0) {
                throw new BusinessException("很遗憾，您来晚了，该商品已经卖完了！");
            }
            
            if (stock < num) {
                throw new BusinessException("剩余库存不足");
            }
            
            // 使用Redis的原子操作扣减库存
            Long newStock = redisTemplate.opsForValue().decrement(seckillKey, num);
            if (newStock != null && newStock < 0) {
                // 如果扣减后为负数，说明库存不足，需要回滚
                redisTemplate.opsForValue().increment(seckillKey, num);
                throw new BusinessException("剩余库存不足");
            }
            
            log.info("Redis库存扣减成功，原库存: {}, 扣减数量: {}, 新库存: {}", stock, num, newStock);
            
        } catch (NumberFormatException e) {
            log.error("Redis库存值格式错误: {}", e.getMessage());
            throw new BusinessException("秒杀商品库存信息异常，请稍后重试");
        }
        
    }
    
    /**
     * 还原Redis库存
     * @param seckillId 秒杀活动ID
     * @param sku 商品SKU
     * @param num 购买数量
     */
    private void restoreRedisStock(Integer seckillId, String sku, Integer num) {
        try {
            // 根据sku是否为空判断是单规格还是多规格商品
            String seckillKey;
            if (StrUtil.isEmpty(sku)) {
                // 单规格商品，key格式为 "seckill:seckillId"
                seckillKey = "seckill:" + seckillId;
            } else {
                // 多规格商品，key格式为 "seckill:seckillId:sku"
                seckillKey = "seckill:" + seckillId + ":" + sku;
            }
            
            redisTemplate.opsForValue().increment(seckillKey, num);
            log.info("还原Redis库存成功，key: {}, 数量: {}", seckillKey, num);
        } catch (Exception e) {
            log.error("还原Redis库存失败: {}", e.getMessage());
        }
    }
    
    /**
     * 处理订单创建
     * @param requestVo 请求参数
     * @param orderData 订单数据
     * @param seckillActivity 秒杀活动信息
     * @param userId 用户ID
     * @return OrderCreateResult
     */
    private SeckillOrderCreateResultVo dealCreateOrder(SeckillTrailRequestVo requestVo,
                                         SeckillTrailRequestVo.GoodsVo orderData,
                                         SeckillActivity seckillActivity,
                                         Integer userId) {
        // 生成订单号
        String payOrderNo = ToolUtils.generateOrderNo("P");
        String orderNo = ToolUtils.generateOrderNo("D");
        
        // 获取支付方式映射
        Map<String, Integer> payTypeMap = paymentUtils.getPayTypeMap();
        Integer payWay = payTypeMap.get(requestVo.getPayWay()) != null ?
                       payTypeMap.get(requestVo.getPayWay()) : 1;
        
        // 试算
        SeckillTrailVo calcParam = trail(requestVo);
        
        // 检查余额支付
        if ("balance".equals(requestVo.getPayWay())) {
            BigDecimal realPay = calcParam.getRealPay();
            BigDecimal userBalance = calcParam.getUserBalance();
            if (realPay.compareTo(userBalance) > 0) {
                throw new BusinessException("您的余额不足以支付该订单，请更换其他支付方式");
            }
        }
        
        // 创建订单
        Order order = new Order();
        order.setPid(0);
        order.setType(3); // 秒杀订单
        order.setOrderNo(orderNo);
        order.setPayOrderNo(payOrderNo);
        order.setUserId(userId);
        order.setTotalNum(orderData.getNum());
        order.setPostage(BigDecimal.ZERO);
        order.setOrderPrice(calcParam.getRealPay()); // 秒杀下和realPay价格一样
        order.setPayWay(payWay);
        order.setPayPrice(calcParam.getRealPay());
        order.setPayPostage(BigDecimal.ZERO); // 秒杀商品不处理邮费
        order.setVipDiscount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setPayStatus(1);
        order.setStatus(2); // 已确认/待支付
        order.setSource(requestVo.getPlatform());
        order.setRemark(requestVo.getRemark());
        order.setCreateTime(LocalDateTime.now());
        
        orderMapper.insert(order);
        Integer orderId = order.getId();
        
        // 记录支付记录
        OrderPayLog payLog = new OrderPayLog();
        payLog.setOrderId(orderId);
        payLog.setPayWay(payWay);
        payLog.setPayOrderNo(payOrderNo);
        payLog.setStatus(1);
        payLog.setCreateTime(LocalDateTime.now());
        orderPayLogMapper.insert(payLog);
        
        // 处理用户收货地址
        UserAddress addressInfo = userAddressMapper.selectOne(
            Wrappers.<UserAddress>lambdaQuery()
                .eq(UserAddress::getId, requestVo.getAddressId())
                .eq(UserAddress::getUserId, userId)
        );
        
        if (addressInfo == null) {
            throw new BusinessException("收货地址异常");
        }
        
        OrderAddress orderAddress = new OrderAddress();
        orderAddress.setOrderId(orderId);
        orderAddress.setUserId(userId);
        orderAddress.setAddressId(requestVo.getAddressId());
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
        
        // 写入订单商品详情
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setOrderId(orderId);
        orderDetail.setGoodsId(seckillActivity.getGoodsId());
        orderDetail.setGoodsName(seckillActivity.getName());
        orderDetail.setPrice(seckillActivity.getSeckillPrice());
        orderDetail.setLogo(seckillActivity.getPic());
        orderDetail.setRuleId(0);
        orderDetail.setRule(orderData.getRule()); // 规格
        orderDetail.setCartNum(orderData.getNum());
        orderDetail.setCouponAmount(BigDecimal.ZERO);
        orderDetail.setVipDiscount(BigDecimal.ZERO);
        orderDetail.setCreateTime(LocalDateTime.now());
        orderDetailMapper.insert(orderDetail);
        
        // 维护状态变更日志
        OrderStatusChange orderStatusChange = new OrderStatusChange();
        orderStatusChange.setOrderId(orderId);
        orderStatusChange.setOriginalStatus(1);
        orderStatusChange.setNewStatus(2);
        orderStatusChange.setMsg("订单创建");
        orderStatusChange.setCreateTime(LocalDateTime.now());
        orderStatusChangeMapper.insert(orderStatusChange);
        
        // 维护关联订单
        SeckillOrder seckillOrder = new SeckillOrder();
        seckillOrder.setOrderId(orderId);
        seckillOrder.setUserId(userId);
        seckillOrder.setSeckillId(orderData.getId());
        seckillOrder.setCreateTime(LocalDateTime.now());
        seckillOrderMapper.insert(seckillOrder);
        
        // 构建返回结果
        SeckillOrderCreateResultVo result = new SeckillOrderCreateResultVo();
        result.setOrderId(orderId);
        result.setPayOrderNo(payOrderNo);
        result.setOrderNo(orderNo);
        result.setCalcParam(calcParam);
        
        return result;
    }

    /**
     * 直接完成订单
     * @param orderId 订单ID
     * @param payOrderNo 支付订单号
     * @param seckillId 秒杀活动ID
     * @param sku 商品SKU
     * @param num 商品数量
     */
    private void completeOrder(Integer orderId, String payOrderNo, Integer seckillId, String sku, Integer num) {
        try {
            // 扣减商品库存、维护销量
            boolean stockNotEnough = dealStockAndSales(seckillId, sku, num);
            int status = 3; // 待发货
            if (stockNotEnough) {
                status = 9; // 库存不足
            }
            
            // 维护状态
            Order order = new Order();
            order.setId(orderId);
            order.setPayStatus(2); // 已支付
            order.setStatus(status);
            order.setPayTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
            
            // 记录日志
            OrderPayLog updatePayLog = new OrderPayLog();
            updatePayLog.setStatus(2); // 已支付
            updatePayLog.setUpdateTime(LocalDateTime.now());
            orderPayLogMapper.update(updatePayLog,
                Wrappers.<OrderPayLog>lambdaQuery()
                    .eq(OrderPayLog::getOrderId, orderId)
                    .eq(OrderPayLog::getPayOrderNo, payOrderNo));
            
            // 维护状态变更日志
            OrderStatusChange statusChange = new OrderStatusChange();
            statusChange.setOrderId(orderId);
            statusChange.setOriginalStatus(2);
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
     * 维护销量
     * @param seckillId 秒杀活动ID
     * @param sku 商品SKU
     * @param num 商品数量
     * @return 库存是否不足
     */
    private boolean dealStockAndSales(Integer seckillId, String sku, Integer num) {
        // 查询秒杀商品信息
        SeckillActivityGoods seckillGoods = seckillActivityGoodsMapper.selectOne(
            Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getActivityId, seckillId)
                .eq(SeckillActivityGoods::getSku, sku)
        );
        
        if (seckillGoods == null || seckillGoods.getStock() <= 0) {
            return true;
        }
        
        // 更新秒杀商品库存和销量
        SeckillActivityGoods updateGoods = new SeckillActivityGoods();
        updateGoods.setId(seckillGoods.getId());
        updateGoods.setSales(seckillGoods.getSales() + num);
        updateGoods.setStock(seckillGoods.getStock() - num);
        seckillActivityGoodsMapper.updateById(updateGoods);
        
        // 查询秒杀活动信息
        SeckillActivity seckillActivity = seckillActivityMapper.selectById(seckillId);
        if (seckillActivity == null || seckillActivity.getStock() <= 0) {
            return true;
        }
        
        // 更新秒杀活动库存和销量
        SeckillActivity updateActivity = new SeckillActivity();
        updateActivity.setId(seckillId);
        updateActivity.setSales(seckillActivity.getSales() + num);
        updateActivity.setStock(seckillActivity.getStock() - num);
        seckillActivityMapper.updateById(updateActivity);
        
        return false;
    }

    /**
     * 获取秒杀信息列表
     * @param requestVo 请求参数
     * @return SeckillListVo
     */
    @Override
    public SeckillListVo getSeckillList(SeckillListRequestVo requestVo) {
        // 获取所有秒杀时间段
        List<SeckillTime> timeList = seckillTimeMapper.selectList(
            Wrappers.<SeckillTime>lambdaQuery()
                .eq(SeckillTime::getStatus, 1)
                .orderByAsc(SeckillTime::getSort)
        );

        // 获取当前小时
        LocalDateTime now = LocalDateTime.now();
        int nowHour = now.getHour();
        if (requestVo.getTime() != null && requestVo.getTime().length() >= 13) {
            try {
                nowHour = Integer.parseInt(requestVo.getTime().substring(11, 13));
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // 如果解析失败，使用当前时间
                log.warn("解析时间参数失败: {}, 使用当前时间", requestVo.getTime());
            }
        }
        
        // 初始化变量
        int seckillHour = 0;
        int seckillTimeId = 0;
        int active = 0;
        int endHour = 0;
        List<SeckillListVo.TimeLineVo> timeLine = new ArrayList<>();
        
        // 限制显示4条
        int offsetLimit = 4;
        int realHour = now.getHour();

        // 按限制条数整理数据
        List<List<SeckillTime>> finalTimeLine = new ArrayList<>();
        int slices = (int) Math.ceil((double) timeList.size() / offsetLimit);
        for (int i = 0; i < slices; i++) {
            int fromIndex = i * offsetLimit;
            int toIndex = Math.min(fromIndex + offsetLimit, timeList.size());
            finalTimeLine.add(timeList.subList(fromIndex, toIndex));
        }

        boolean hasMatch = false;
        for (List<SeckillTime> v : finalTimeLine) {
            for (int key = 0; key < v.size(); key++) {
                SeckillTime vo = v.get(key);
                
                if (nowHour >= vo.getStartHour() && nowHour < (vo.getStartHour() + vo.getContinueHour())) {
                    seckillTimeId = vo.getId();
                    seckillHour = vo.getStartHour();
                    active = key;
                    endHour = vo.getStartHour() + vo.getContinueHour();

                    // 构建时间线
                    for (int timeIndex = 0; timeIndex < v.size(); timeIndex++) {
                        SeckillTime val = v.get(timeIndex);
                        int runTime = val.getStartHour() + val.getContinueHour();
                        String hour = val.getStartHour() < 10 ? "0" + val.getStartHour() : String.valueOf(val.getStartHour());
                        hour += ":00";
                        
                        SeckillListVo.TimeLineVo timeLineVo = new SeckillListVo.TimeLineVo();
                        timeLineVo.setStartHour(hour);
                        
                        if (realHour >= val.getStartHour() && realHour < runTime) {
                            timeLineVo.setStatus(2); // 进行中
                        } else if (realHour >= runTime) {
                            timeLineVo.setStatus(3); // 已结束
                        } else {
                            timeLineVo.setStatus(1); // 未开始
                        }
                        
                        timeLine.add(timeLineVo);
                    }
                    hasMatch = true;
                    break;
                }
            }

            if (hasMatch) {
                break;
            }
        }

        // 查询秒杀商品列表
        List<SeckillActivity> seckillActivities = seckillActivityMapper.selectList(
            Wrappers.<SeckillActivity>lambdaQuery()
                .select(SeckillActivity::getId, SeckillActivity::getGoodsId,
                       SeckillActivity::getGoodsRule, SeckillActivity::getPic,
                       SeckillActivity::getName, SeckillActivity::getOriginalPrice,
                       SeckillActivity::getSeckillPrice, SeckillActivity::getStock,
                       SeckillActivity::getSales, SeckillActivity::getStatus)
                .eq(SeckillActivity::getStatus, 2)
                .eq(SeckillActivity::getIsOpen, 1)
                .eq(SeckillActivity::getSeckillTimeId, seckillTimeId)
                .lt(SeckillActivity::getStartTime, now)
                .gt(SeckillActivity::getEndTime, now)
                .orderByDesc(SeckillActivity::getId)
        );

        // 转换为VO
        List<SeckillListVo.SeckillItemVo> seckillItems = new ArrayList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        
        for (SeckillActivity activity : seckillActivities) {
            SeckillListVo.SeckillItemVo item = new SeckillListVo.SeckillItemVo();
            item.setId(activity.getId());
            item.setGoodsId(activity.getGoodsId());
            item.setGoodsRule(activity.getGoodsRule());
            item.setPic(imagesHelper.getGoodsLogoStr(activity.getPic(), storeDomain));
            item.setName(activity.getName());
            item.setOriginalPrice(activity.getOriginalPrice());
            item.setSeckillPrice(activity.getSeckillPrice());
            item.setStock(activity.getStock());
            item.setSales(activity.getSales());
            item.setStatus(activity.getStatus());
            seckillItems.add(item);
        }

        // 分页处理
        int total = seckillItems.size();
        int fromIndex = (requestVo.getPage() - 1) * requestVo.getLimit();
        int toIndex = Math.min(fromIndex + requestVo.getLimit(), total);
        List<SeckillListVo.SeckillItemVo> pagedItems = seckillItems.subList(fromIndex, toIndex);

        // 构建返回结果
        SeckillListVo result = new SeckillListVo();
        result.setStartHour(seckillHour);
        result.setActive(active);
        result.setEndHour(now.toLocalDate() + " " + endHour + ":00:00");
        result.setList(pagedItems);
        result.setTimeLine(timeLine);

        return result;
    }

}