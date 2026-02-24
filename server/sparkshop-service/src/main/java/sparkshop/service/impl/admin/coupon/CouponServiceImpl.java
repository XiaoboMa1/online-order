// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.coupon;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.CouponReceiveEnum;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.coupon.CouponGoods;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.intefaces.admin.coupon.ICouponService;
import sparkshop.service.mapper.coupon.CouponGoodsMapper;
import sparkshop.service.mapper.coupon.CouponMapper;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.validate.admin.coupon.CouponAddValidate;
import sparkshop.service.vo.admin.coupon.*;
import sparkshop.service.vo.admin.goods.GoodsCouponVo;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponServiceImpl implements ICouponService {

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponGoodsMapper couponGoodsMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 获取优惠券列表
     * @param queryVo CouponQueryVo
     * @return PageResult<CouponVo>
     */
    @Override
    public PageResult<CouponVo> getCouponList(CouponQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<Coupon> queryWrapper = new QueryWrapper<>();

        if (!queryVo.getName().isBlank()) {
            queryWrapper.like("name", queryVo.getName());
        }

        if (queryVo.getStatus() > 0) {
            queryWrapper.eq("status", queryVo.getStatus());
        }

        queryWrapper.orderByDesc("id");
        Page<Coupon> couponRes = couponMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<CouponVo> couponVoList = BeanUtil.copyToList(couponRes.getRecords(), CouponVo.class);

        return PageResult.iPageHandle(couponRes.getTotal(), pageNo, pageSize, couponVoList);
    }

    /**
     * 添加优惠券
     * @param validate CouponAddValidate
     */
    @Override
    @Transactional
    public void addCoupon(CouponAddValidate validate) {

        if (validate.getType().equals(1)) {
            if (validate.getAmount() == null || validate.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("优惠券面额需要大于0");
            }
        } else {
            if (validate.getDiscount() == null || validate.getDiscount().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("优惠折扣需要大于0");
            }
        }

        if (validate.getIsLimitNum().equals(1) && (validate.getTotalNum() == null || validate.getTotalNum() < 0)) {
            throw new BusinessException("发放数量要大于等于0");
        }

        if (validate.getIsThreshold().equals(1) && (validate.getThresholdAmount() == null
                || validate.getThresholdAmount().compareTo(BigDecimal.ZERO) < 0)) {
            throw new BusinessException("门槛金额要大于等于0");
        }

        if (validate.getValidityType().equals(1)) {
            if (CollectionUtils.isEmpty(validate.getDatetimeRange())) {
                throw new BusinessException("有效期不能为空");
            }
        } else {
            if (validate.getReceiveUsefulDay() == null || validate.getReceiveUsefulDay() < 0) {
                throw new BusinessException("领取有效期不能为空");
            }
        }

        if (validate.getJoinGoods().equals(2) && CollectionUtils.isEmpty(validate.getSelectedGoods())) {
            throw new BusinessException("活动商品不能为空");
        }

        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(validate, coupon);
        if (!CollectionUtils.isEmpty(validate.getDatetimeRange())) {
            coupon.setStartTime(ToolUtils.time2LocalDateTime(validate.getDatetimeRange().get(0)));
            coupon.setEndTime(ToolUtils.time2LocalDateTime(validate.getDatetimeRange().get(1)));
        }
        coupon.setCreateTime(ToolUtils.nowDateTime());
        couponMapper.insert(coupon);

        if (!CollectionUtils.isEmpty(validate.getSelectedGoods())) {

            List<CouponGoods> couponGoodsList = new LinkedList<>();
            validate.getSelectedGoods().forEach(goodsId -> {
                CouponGoods couponGoods = new CouponGoods();
                couponGoods.setCouponId(coupon.getId());
                couponGoods.setGoodsId(goodsId);
                couponGoods.setCreateTime(ToolUtils.nowDateTime());

                couponGoodsList.add(couponGoods);
            });

            couponMapper.insertBatch(couponGoodsList);
        }
    }

    @Override
    public List<CouponGoodsVo> getCouponGoods(Integer id) {

        List<CouponGoods> couponGoodsList = couponGoodsMapper.selectList(Wrappers.<CouponGoods>lambdaQuery().eq(CouponGoods::getCouponId, id));
        List<Integer> goodsIds = couponGoodsList.stream().map(CouponGoods::getGoodsId).toList();
        List<Goods> goodsList = goodsMapper.selectList(Wrappers.<Goods>lambdaQuery().in(Goods::getId, goodsIds));

        List<CouponGoodsVo> couponGoodsVoList = new LinkedList<>();
        for (Goods goods : goodsList) {
            CouponGoodsVo couponGoodsVo = new CouponGoodsVo();
            BeanUtils.copyProperties(goods, couponGoodsVo);
            couponGoodsVoList.add(couponGoodsVo);
        }

        return couponGoodsVoList;
    }

    /**
     * 获取某个优惠券领取记录
     * @param queryVo CouponLogQueryVo
     * @return PageResult<CouponReceiveLogVo>
     */
    @Override
    public PageResult<CouponReceiveLogVo> getCouponReceiveLog(CouponLogQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<CouponReceiveLog> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("coupon_id", queryVo.getId());
        queryWrapper.orderByDesc("id");
        Page<CouponReceiveLog> logRes = couponReceiveLogMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<CouponReceiveLogVo> logVoList = new LinkedList<>();
        for (CouponReceiveLog couponReceiveLog : logRes.getRecords()) {

            CouponReceiveLogVo vo = new CouponReceiveLogVo();
            BeanUtils.copyProperties(couponReceiveLog, vo);

            logVoList.add(vo);
        }

        return PageResult.iPageHandle(logRes.getTotal(), pageNo, pageSize, logVoList);
    }

    /**
     * 获取所有的优惠券领取记录
     * @param queryVo CouponReceiveLogQueryVo
     * @return PageResult<CouponReceiveLogVo>
     */
    @Override
    public PageResult<CouponReceiveLogVo> getReceiveLogs(CouponReceiveLogQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<CouponReceiveLog> queryWrapper = new QueryWrapper<>();
        if (queryVo.getStatus() != null && queryVo.getStatus() > 0) {
            queryWrapper.eq("status", queryVo.getStatus());
        }

        if (StringUtils.isNotBlank(queryVo.getUserName())) {
            queryWrapper.like("name", queryVo.getUserName());
        }

        queryWrapper.orderByDesc("id");
        Page<CouponReceiveLog> logRes = couponReceiveLogMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 转可输出vo
        List<CouponReceiveLogVo> logVoList = new LinkedList<>();
        for (CouponReceiveLog couponReceiveLog : logRes.getRecords()) {

            CouponReceiveLogVo vo = new CouponReceiveLogVo();
            BeanUtils.copyProperties(couponReceiveLog, vo);

            // 补全优惠券信息
            Coupon coupon = couponMapper.selectById(vo.getCouponId());
            CouponVo couponVo = new CouponVo();
            BeanUtils.copyProperties(coupon, couponVo);
            vo.setCoupon(couponVo);

            // 状态描述
            vo.setStatusTxt(CouponReceiveEnum.getMsgByCode(vo.getStatus()));
            logVoList.add(vo);
        }

        return PageResult.iPageHandle(logRes.getTotal(), pageNo, pageSize, logVoList);
    }

    /**
     * 优惠券详情
     * @param id Integer
     * @return List<GoodsCouponVo>
     */
    @Override
    public List<GoodsCouponVo> getCouponDetail(Integer id) {

        List<CouponGoods> goodsList = couponGoodsMapper.selectList(new QueryWrapper<CouponGoods>().eq("coupon_id", id));
        List<Integer> goodsIds = goodsList.stream().map(CouponGoods::getGoodsId).collect(Collectors.toList());
        List<GoodsCouponVo> goodsCouponVoList = new LinkedList<>();

        if (!CollectionUtils.isEmpty(goodsIds)) {

            List<Goods> goodsRes = goodsMapper.selectList(new QueryWrapper<Goods>().select("id,name,price").in("id", goodsIds));
            for (Goods goods : goodsRes) {

                GoodsCouponVo goodsCouponVo = new GoodsCouponVo();
                BeanUtils.copyProperties(goods, goodsCouponVo);

                goodsCouponVoList.add(goodsCouponVo);
            }
        }

        return goodsCouponVoList;
    }

    /**
     * 作废优惠券
     * @param id Integer
     */
    @Override
    public void closeCoupon(Integer id) {

        Coupon coupon = new Coupon();
        coupon.setId(id);
        coupon.setStatus(YesNoEnum.NO.getCode());
        coupon.setUpdateTime(ToolUtils.nowDateTime());

        couponMapper.updateById(coupon);
    }

    /**
     * 返还订单消耗的优惠券
     * @param orderId Integer
     */
    @Override
    @Transactional
    public void returnCoupon(Integer orderId) {

        CouponReceiveLog usedCoupon = couponReceiveLogMapper.selectOne(Wrappers.<CouponReceiveLog>lambdaQuery()
                .select(CouponReceiveLog::getId, CouponReceiveLog::getCouponId, CouponReceiveLog::getEndTime)
                .eq(CouponReceiveLog::getOrderId, orderId)
        );

        if (usedCoupon != null) {

            CouponReceiveLog couponReceiveLog = new CouponReceiveLog();
            couponReceiveLog.setId(usedCoupon.getId());
            couponReceiveLog.setOrderId(0);
            couponReceiveLog.setStatus(ToolUtils.nowDateTime().isAfter(usedCoupon.getEndTime()) ? 3 : 1);
            couponReceiveLog.setUpdateTime(ToolUtils.nowDateTime());

            Coupon couponInfo = couponMapper.selectForUpdate((long) usedCoupon.getCouponId());

            Coupon couponData = new Coupon();
            couponData.setId(couponInfo.getId());
            couponInfo.setUsedNum(couponInfo.getUsedNum() - 1);

            couponMapper.updateById(couponData);
        }
    }
}
