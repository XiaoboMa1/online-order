// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.coupon;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.coupon.CouponGoods;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.intefaces.front.coupon.IFrontCouponService;
import sparkshop.service.mapper.coupon.CouponGoodsMapper;
import sparkshop.service.mapper.coupon.CouponMapper;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.vo.front.coupon.CouponListRequestVo;
import sparkshop.service.vo.front.coupon.GoodsCouponResponseVo;
import sparkshop.service.vo.front.coupon.MyCouponListRequestVo;
import sparkshop.service.vo.front.coupon.MyCouponListResponseVo;
import sparkshop.service.vo.front.coupon.MyValidCouponRequestVo;
import sparkshop.service.vo.front.coupon.MyValidCouponResponseVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FrontCouponServiceImpl implements IFrontCouponService {

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponGoodsMapper couponGoodsMapper;

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    /**
     * 获取可领取的优惠券
     * @param goodsId 商品ID
     * @return List<GoodsCouponResponseVo>
     */
    @Override
    public List<GoodsCouponResponseVo> getCanReceiveList(Integer goodsId) {
        // 一键过期优惠券
        Coupon updateCoupon = new Coupon();
        updateCoupon.setStatus(3);
        updateCoupon.setUpdateTime(LocalDateTime.now());
        couponMapper.update(updateCoupon, new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getValidityType, 1)
                .lt(Coupon::getEndTime, LocalDateTime.now()));

        List<GoodsCouponResponseVo> couponList = new ArrayList<>();

        // 获取通用券（join_goods = 1，全部商品可用）
        List<Coupon> commonCoupons = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getJoinGoods, 1)
                .eq(Coupon::getStatus, 1)
                .select(Coupon::getId, Coupon::getName, Coupon::getType, Coupon::getAmount,
                        Coupon::getMaxReceiveNum, Coupon::getValidityType, Coupon::getStartTime,
                        Coupon::getEndTime, Coupon::getReceiveUsefulDay, Coupon::getIsThreshold,
                        Coupon::getThresholdAmount, Coupon::getDiscount));

        // 获取商品券
        List<Coupon> goodsCoupons = new ArrayList<>();
        if (goodsId != null) {
            List<CouponGoods> couponGoodsList = couponGoodsMapper.selectList(
                    new LambdaQueryWrapper<CouponGoods>()
                            .eq(CouponGoods::getGoodsId, goodsId));

            if (!couponGoodsList.isEmpty()) {
                List<Integer> couponIds = couponGoodsList.stream()
                        .map(CouponGoods::getCouponId)
                        .collect(Collectors.toList());

                goodsCoupons = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                        .in(Coupon::getId, couponIds)
                        .eq(Coupon::getStatus, 1)
                        .select(Coupon::getId, Coupon::getName, Coupon::getType, Coupon::getAmount,
                                Coupon::getMaxReceiveNum, Coupon::getValidityType, Coupon::getStartTime,
                                Coupon::getEndTime, Coupon::getReceiveUsefulDay, Coupon::getIsThreshold,
                                Coupon::getThresholdAmount, Coupon::getDiscount));
            }
        }

        // 合并通用券和商品券
        List<Coupon> allCoupons = new ArrayList<>();
        allCoupons.addAll(commonCoupons);
        allCoupons.addAll(goodsCoupons);

        // 获取用户已领取的优惠券数量
        Map<Integer, Integer> userCouponNum = new HashMap<>();
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo != null && !allCoupons.isEmpty()) {
            List<Integer> couponIds = allCoupons.stream()
                    .map(Coupon::getId)
                    .collect(Collectors.toList());

            List<CouponReceiveLog> receivedCoupons = couponReceiveLogMapper.selectList(
                    new LambdaQueryWrapper<CouponReceiveLog>()
                            .in(CouponReceiveLog::getCouponId, couponIds)
                            .eq(CouponReceiveLog::getUserId, userInfo.getId()));

            for (CouponReceiveLog log : receivedCoupons) {
                userCouponNum.put(log.getCouponId(), userCouponNum.getOrDefault(log.getCouponId(), 0) + 1);
            }
        }

        // 转换为响应VO
        for (Coupon coupon : allCoupons) {
            GoodsCouponResponseVo vo = new GoodsCouponResponseVo();
            BeanUtils.copyProperties(coupon, vo);

            // 检查用户是否已领取
            Integer receivedNum = userCouponNum.getOrDefault(coupon.getId(), 0);
            vo.setReceived(receivedNum >= coupon.getMaxReceiveNum() ? 1 : 0);

            couponList.add(vo);
        }

        return couponList;
    }

    /**
     * 获取我的可用优惠券
     * @param requestVo 请求参数
     * @return 可用优惠券列表
     */
    @Override
    public List<MyValidCouponResponseVo> getMyValidCoupon(MyValidCouponRequestVo requestVo) {
        // 获取用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            return new ArrayList<>();
        }

        // 一键设置过期优惠券
        CouponReceiveLog updateLog = new CouponReceiveLog();
        updateLog.setStatus(3);
        updateLog.setUpdateTime(LocalDateTime.now());
        couponReceiveLogMapper.update(updateLog, new LambdaQueryWrapper<CouponReceiveLog>()
                .eq(CouponReceiveLog::getUserId, userInfo.getId())
                .lt(CouponReceiveLog::getEndTime, LocalDateTime.now()));

        // 获取用户未使用的优惠券
        List<CouponReceiveLog> userCoupons = couponReceiveLogMapper.selectList(new LambdaQueryWrapper<CouponReceiveLog>()
                .eq(CouponReceiveLog::getUserId, userInfo.getId())
                .eq(CouponReceiveLog::getStatus, YesNoEnum.YES.getCode())
                .select(CouponReceiveLog::getCode, CouponReceiveLog::getCouponId,
                        CouponReceiveLog::getCouponName, CouponReceiveLog::getStartTime,
                        CouponReceiveLog::getEndTime)
                .orderByDesc(CouponReceiveLog::getEndTime));

        if (userCoupons.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取优惠券ID列表
        List<Integer> couponIds = userCoupons.stream()
                .map(CouponReceiveLog::getCouponId)
                .collect(Collectors.toList());

        // 获取优惠券详细信息
        List<Coupon> coupons = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .in(Coupon::getId, couponIds));

        // 获取优惠券关联的商品
        List<CouponGoods> couponGoodsList = couponGoodsMapper.selectList(
                new LambdaQueryWrapper<CouponGoods>().in(CouponGoods::getCouponId, couponIds));

        // 构建优惠券商品限制映射
        Map<Integer, List<Integer>> couponGoodsLimit = new HashMap<>();
        for (CouponGoods cg : couponGoodsList) {
            couponGoodsLimit.computeIfAbsent(cg.getCouponId(), k -> new ArrayList<>()).add(cg.getGoodsId());
        }

        // 构建优惠券信息映射
        Map<Integer, Coupon> couponInfoMap = coupons.stream()
                .collect(Collectors.toMap(Coupon::getId, c -> c));

        // 构建商品限制映射
        Map<Integer, Boolean> goodsLimit = new HashMap<>();
        if (requestVo.getGoods() != null) {
            for (MyValidCouponRequestVo.GoodsItem goods : requestVo.getGoods()) {
                goodsLimit.put(goods.getGoodsId(), true);
            }
        }

        // 查出不可使用的优惠券
        Set<Integer> cannotUse = new HashSet<>();
        for (Map.Entry<Integer, List<Integer>> entry : couponGoodsLimit.entrySet()) {
            Integer couponId = entry.getKey();
            List<Integer> goodsIds = entry.getValue();
            
            boolean has = false;
            for (Integer goodsId : goodsIds) {
                if (goodsLimit.containsKey(goodsId)) {
                    has = true;
                    break;
                }
            }
            
            if (!has) {
                cannotUse.add(couponId);
            }
        }

        // 处理金额
        BigDecimal amount = requestVo.getAmount() != null ? requestVo.getAmount() : BigDecimal.ZERO;

        // 构建结果列表
        List<MyValidCouponResponseVo> result = new ArrayList<>();
        for (CouponReceiveLog log : userCoupons) {
            Integer couponId = log.getCouponId();
            
            // 检查是否不可使用
            if (cannotUse.contains(couponId)) {
                continue;
            }

            Coupon coupon = couponInfoMap.get(couponId);
            if (coupon == null) {
                continue;
            }

            // 判断门槛
            if (coupon.getIsThreshold() != null && coupon.getIsThreshold() == 1 &&
                amount.compareTo(coupon.getThresholdAmount()) < 0) {
                continue;
            }

            // 构建响应VO
            MyValidCouponResponseVo vo = new MyValidCouponResponseVo();
            vo.setCode(log.getCode());
            vo.setCouponId(couponId);
            vo.setName(log.getCouponName());
            vo.setType(coupon.getType());
            vo.setAmount(coupon.getAmount());
            vo.setMaxReceiveNum(coupon.getMaxReceiveNum());
            vo.setValidityType(coupon.getValidityType());
            vo.setStartTime(log.getStartTime());
            vo.setEndTime(log.getEndTime());
            vo.setReceiveUsefulDay(coupon.getReceiveUsefulDay());
            vo.setIsThreshold(coupon.getIsThreshold());
            vo.setThresholdAmount(coupon.getThresholdAmount());
            vo.setDiscount(coupon.getDiscount());

            result.add(vo);
        }

        return result;
    }

    /**
     * 用户领取优惠券
     * @param couponId 优惠券ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Integer couponId) {
        // 获取用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("请先登录");
        }

        // 一键过期优惠券
        Coupon updateCoupon = new Coupon();
        updateCoupon.setStatus(3);
        updateCoupon.setUpdateTime(LocalDateTime.now());
        couponMapper.update(updateCoupon, new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getValidityType, 1)
                .lt(Coupon::getEndTime, LocalDateTime.now()));

        // 查询优惠券信息并加锁
        Coupon coupon = couponMapper.selectOne(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getId, couponId)
                .eq(Coupon::getStatus, YesNoEnum.YES.getCode())
                .last("FOR UPDATE"));

        if (coupon == null) {
            throw new BusinessException("优惠券异常");
        }

        // 检测是否还可以领取
        if (coupon.getIsLimitNum() == 1 && coupon.getReceivedNum() >= coupon.getTotalNum()) {
            
            // 更新优惠券状态为已领取完
            Coupon statusUpdate = new Coupon();
            statusUpdate.setStatus(4);
            statusUpdate.setUpdateTime(LocalDateTime.now());
            couponMapper.update(statusUpdate, new LambdaQueryWrapper<Coupon>()
                    .eq(Coupon::getId, couponId));
            
            throw new BusinessException("优惠券已经领取完了");
        }

        // 查询用户已领取该优惠券的数量
        Long userHasReceived = couponReceiveLogMapper.selectCount(new LambdaQueryWrapper<CouponReceiveLog>()
                .eq(CouponReceiveLog::getUserId, userInfo.getId())
                .eq(CouponReceiveLog::getCouponId, couponId));

        if (userHasReceived >= coupon.getMaxReceiveNum()) {
            throw new BusinessException("您不可以再领取该优惠券了");
        }

        // 计算有效期
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (coupon.getValidityType() != null && coupon.getValidityType() == 1) {
            startDate = coupon.getStartTime();
            endDate = coupon.getEndTime();
        } else if (coupon.getValidityType() != null && coupon.getValidityType() == 2) {
            startDate = LocalDateTime.now();
            endDate = LocalDateTime.now().plusDays(coupon.getReceiveUsefulDay());
        }

        // 记录领取
        CouponReceiveLog receiveLog = new CouponReceiveLog();
        receiveLog.setCode(java.util.UUID.randomUUID().toString().replace("-", ""));
        receiveLog.setCouponId(couponId);
        receiveLog.setCouponName(coupon.getName());
        receiveLog.setUserId(userInfo.getId());
        receiveLog.setUserName(userInfo.getNickname());
        receiveLog.setStatus(YesNoEnum.YES.getCode());
        receiveLog.setStartTime(startDate);
        receiveLog.setEndTime(endDate);
        receiveLog.setCreateTime(LocalDateTime.now());
        couponReceiveLogMapper.insert(receiveLog);

        // 检查是否领取完
        if (coupon.getIsLimitNum() == 1 && coupon.getReceivedNum() + 1 >= coupon.getTotalNum()) {
            Coupon statusUpdate = new Coupon();
            statusUpdate.setStatus(4);
            statusUpdate.setUpdateTime(LocalDateTime.now());
            couponMapper.update(statusUpdate, new LambdaQueryWrapper<Coupon>()
                    .eq(Coupon::getId, couponId));
        }

        // 增加领取数量
        couponMapper.update(null, new LambdaUpdateWrapper<Coupon>()
                .eq(Coupon::getId, couponId)
                .setSql("received_num = received_num + 1"));
    }

    /**
     * 获取全部可领取的优惠券列表
     * @param requestVo 请求参数
     * @return 优惠券列表响应
     */
    @Override
    public PageResult<GoodsCouponResponseVo> getCouponList(CouponListRequestVo requestVo) {
        // 一键过期优惠券
        Coupon updateCoupon = new Coupon();
        updateCoupon.setStatus(3);
        updateCoupon.setUpdateTime(LocalDateTime.now());
        couponMapper.update(updateCoupon, new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getValidityType, 1)
                .lt(Coupon::getEndTime, LocalDateTime.now()));

        // 构建查询条件
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, 1)
                .select(Coupon::getId, Coupon::getName, Coupon::getType, Coupon::getAmount,
                        Coupon::getMaxReceiveNum, Coupon::getValidityType, Coupon::getStartTime,
                        Coupon::getEndTime, Coupon::getReceiveUsefulDay, Coupon::getIsThreshold,
                        Coupon::getThresholdAmount, Coupon::getDiscount);

        // 按类型筛选
        if (requestVo.getType() != null && requestVo.getType() != 0) {
            queryWrapper.eq(Coupon::getType, requestVo.getType());
        }
        queryWrapper.orderByDesc(Coupon::getId);

        // 分页查询
        IPage<Coupon> page = new Page<>(requestVo.getPage(), requestVo.getLimit());
        IPage<Coupon> couponPage = couponMapper.selectPage(page, queryWrapper);

        // 获取用户已领取的优惠券数量
        Map<Integer, Integer> userCouponNum = new HashMap<>();
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo != null && !couponPage.getRecords().isEmpty()) {
            List<Integer> couponIds = couponPage.getRecords().stream()
                    .map(Coupon::getId)
                    .collect(Collectors.toList());

            List<CouponReceiveLog> receivedCoupons = couponReceiveLogMapper.selectList(
                    new LambdaQueryWrapper<CouponReceiveLog>()
                            .in(CouponReceiveLog::getCouponId, couponIds)
                            .eq(CouponReceiveLog::getUserId, userInfo.getId()));

            for (CouponReceiveLog log : receivedCoupons) {
                userCouponNum.put(log.getCouponId(), userCouponNum.getOrDefault(log.getCouponId(), 0) + 1);
            }
        }

        // 转换为响应VO
        List<GoodsCouponResponseVo> couponList = new ArrayList<>();
        for (Coupon coupon : couponPage.getRecords()) {
            GoodsCouponResponseVo vo = new GoodsCouponResponseVo();
            BeanUtils.copyProperties(coupon, vo);

            // 检查用户是否已领取
            Integer receivedNum = userCouponNum.getOrDefault(coupon.getId(), 0);
            vo.setReceived(receivedNum >= coupon.getMaxReceiveNum() ? 1 : 0);

            couponList.add(vo);
        }

        // 使用PageResult构建分页信息
        return PageResult.iPageHandle(
            couponPage.getTotal(),
            (long) requestVo.getPage(),
            (long) requestVo.getLimit(),
            couponList
        );
    }

    /**
     * 获取我的优惠券列表
     * @param requestVo 请求参数
     * @return 我的优惠券分页响应
     */
    @Override
    public PageResult<MyCouponListResponseVo> getMyCouponList(MyCouponListRequestVo requestVo) {
        // 获取用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException("请先登录");
        }

        // 一键设置过期优惠券
        CouponReceiveLog updateLog = new CouponReceiveLog();
        updateLog.setStatus(3);
        updateLog.setUpdateTime(LocalDateTime.now());
        couponReceiveLogMapper.update(updateLog, new LambdaQueryWrapper<CouponReceiveLog>()
                .eq(CouponReceiveLog::getUserId, userInfo.getId())
                .lt(CouponReceiveLog::getEndTime, LocalDateTime.now()));

        // 构建查询条件
        LambdaQueryWrapper<CouponReceiveLog> queryWrapper = new LambdaQueryWrapper<CouponReceiveLog>()
                .eq(CouponReceiveLog::getUserId, userInfo.getId())
                .select(CouponReceiveLog::getId, CouponReceiveLog::getCouponId,
                        CouponReceiveLog::getCouponName, CouponReceiveLog::getStatus,
                        CouponReceiveLog::getStartTime, CouponReceiveLog::getEndTime,
                        CouponReceiveLog::getCreateTime, CouponReceiveLog::getUsedTime);

        // 按状态筛选
        if (requestVo.getStatus() != null) {
            if (requestVo.getStatus().equals(1)) {
                queryWrapper.eq(CouponReceiveLog::getStatus, requestVo.getStatus());
            } else {
                queryWrapper.in(CouponReceiveLog::getStatus, Arrays.asList(2, 3));
            }
        }

        // 按创建时间倒序
        queryWrapper.orderByDesc(CouponReceiveLog::getId);

        // 分页查询
        IPage<CouponReceiveLog> page = new Page<>(requestVo.getPage(), requestVo.getLimit());
        IPage<CouponReceiveLog> couponPage = couponReceiveLogMapper.selectPage(page, queryWrapper);

        if (couponPage.getRecords().isEmpty()) {
            return PageResult.iPageHandle(0L, (long) requestVo.getPage(), (long) requestVo.getLimit(), new ArrayList<>());
        }

        // 获取优惠券ID列表
        List<Integer> couponIds = couponPage.getRecords().stream()
                .map(CouponReceiveLog::getCouponId)
                .collect(Collectors.toList());

        // 获取优惠券详细信息
        List<Coupon> coupons = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .in(Coupon::getId, couponIds)
                .select(Coupon::getId, Coupon::getName, Coupon::getType, Coupon::getAmount,
                        Coupon::getValidityType, Coupon::getStartTime, Coupon::getEndTime,
                        Coupon::getReceiveUsefulDay, Coupon::getIsThreshold,
                        Coupon::getThresholdAmount, Coupon::getDiscount));

        // 构建优惠券信息映射
        Map<Integer, Coupon> couponInfoMap = coupons.stream()
                .collect(Collectors.toMap(Coupon::getId, c -> c));

        // 转换为响应VO
        List<MyCouponListResponseVo> couponList = new ArrayList<>();
        for (CouponReceiveLog log : couponPage.getRecords()) {
            MyCouponListResponseVo vo = new MyCouponListResponseVo();
            // 获取优惠券详细信息
            Coupon coupon = couponInfoMap.get(log.getCouponId());
            if (coupon != null) {
                BeanUtils.copyProperties(coupon, vo);
                vo.setEndTime(log.getEndTime());
                vo.setStatus(log.getStatus());
                vo.setUsedTime(log.getUsedTime());
            }
            couponList.add(vo);
        }

        // 使用PageResult构建分页信息
        return PageResult.iPageHandle(
            couponPage.getTotal(),
            (long) requestVo.getPage(),
            (long) requestVo.getLimit(),
            couponList
        );
    }
}