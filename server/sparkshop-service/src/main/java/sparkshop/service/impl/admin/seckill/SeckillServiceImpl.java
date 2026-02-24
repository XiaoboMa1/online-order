// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.seckill;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.SeckillActivityEnum;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillActivityGoods;
import sparkshop.service.entity.seckill.SeckillTime;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.seckill.ISeckillService;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.mapper.seckill.SeckillActivityGoodsMapper;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillTimeMapper;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillAddValidate;
import sparkshop.service.validate.admin.seckill.SeckillEditValidate;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.admin.goods.SeckillActivityGoodsVo;
import sparkshop.service.vo.admin.seckill.SeckillActivityVo;
import sparkshop.service.vo.admin.seckill.SeckillLimitVo;
import sparkshop.service.vo.admin.seckill.SeckillQueryVo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class SeckillServiceImpl implements ISeckillService {

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private SeckillTimeMapper seckillTimeMapper;

    @Autowired
    private SeckillActivityGoodsMapper seckillActivityGoodsMapper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    /**
     * 获取秒杀商品列表
     * @param queryVo SeckillQueryVo
     * @return PageResult<SeckillActivityVo>
     */
    @Override
    public PageResult<SeckillActivityVo> getSeckillList(SeckillQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<SeckillActivity> queryWrapper = new QueryWrapper<>();

        if (StringUtils.isNotBlank(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        if (queryVo.getStatus() != null && queryVo.getStatus() > 0) {
            queryWrapper.eq("status", queryVo.getStatus());
        }

        queryWrapper.orderByDesc("id");
        Page<SeckillActivity> seckillRes = seckillActivityMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<SeckillActivityVo> seckillActivityList = new LinkedList<>();
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (SeckillActivity seckillActivity : seckillRes.getRecords()) {

            SeckillActivityVo vo = new SeckillActivityVo();
            BeanUtils.copyProperties(seckillActivity, vo);

            // 状态
            vo.setStatusTxt(SeckillActivityEnum.getMsgByCode(vo.getStatus()));
            // 展示图片
            vo.setPic(imagesHelper.getFullImageOneUrl(vo.getPic(),  storeDomain));
            SeckillTime seckillTime = seckillTimeMapper.selectById(vo.getSeckillTimeId());
            vo.setTimeDesc("从" + seckillTime.getStartHour() + "时开始持续 " + seckillTime.getContinueHour() + "小时");

            seckillActivityList.add(vo);
        }

        return PageResult.iPageHandle(seckillRes.getTotal(), pageNo, pageSize, seckillActivityList);
    }

    /**
     * 添加秒杀
     * @param validate SeckillAddValidate
     */
    @Override
    @Transactional
    public void addSeckill(SeckillAddValidate validate) {

        checkParam(validate);

        SeckillEditValidate seckillEditValidate = new SeckillEditValidate();
        BeanUtils.copyProperties(validate, seckillEditValidate);
        dealSeckillActivity(seckillEditValidate, "add");
    }

    /**
     * 编辑秒杀
     * @param validate SeckillEditValidate
     */
    @Override
    @Transactional
    public void editSeckill(SeckillEditValidate validate) {

        List<String> activityTime = validate.getActivityTime();
        for (int i = 0; i < activityTime.size(); i++) {
            activityTime.set(i, activityTime.get(i).replace("T", " "));
        }
        validate.setActivityTime(activityTime);

        checkParam(validate);

        // 获取活动信息
        SeckillActivity info = seckillActivityMapper.selectById(validate.getId());
        List<SeckillActivityGoods> activityGoodsList = seckillActivityGoodsMapper.selectList(Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getActivityId, info.getId()));

        SeckillTime startHourInfo = seckillTimeMapper.selectOne(Wrappers.
                <SeckillTime>lambdaQuery().eq(SeckillTime::getId, validate.getSeckillTimeId()).last("limit 1"));
        List<Integer> startHourList = new LinkedList<>();
        Integer startHour = startHourInfo.getStartHour();
        for (int i = 0; i < startHourInfo.getContinueHour(); i++) {
            startHourList.add(startHour + i);
        }

        // 限制进行中的活动不得更改，防止数据错乱
        if (info.getStartTime().isBefore(ToolUtils.nowDateTime())
                && info.getEndTime().isAfter(ToolUtils.nowDateTime())
                && startHourList.contains(ToolUtils.nowDateTime().getHour())
                && info.getSeckillTimeId().equals(validate.getSeckillTimeId())) {

            throw new BusinessException("该活动时间正在进行中，不可修改");
        }

        // 移除旧的key
        for (SeckillActivityGoods goods : activityGoodsList) {
            String redisKey = "seckill:" + goods.getId() + ":" + goods.getSku();
            redisTemplate.delete(redisKey);
        }

        dealSeckillActivity(validate, "edit");
    }

    /**
     * 获取活动编辑信息
     * @param activityId Integer
     * @return List<SeckillActivityGoodsVo>
     */
    @Override
    public List<SeckillActivityGoodsVo> getActivityInfo(Integer activityId) {

        SeckillActivity info = seckillActivityMapper.selectById(activityId);
        List<SeckillActivityGoods> activityGoods = seckillActivityGoodsMapper.selectList(Wrappers.
                <SeckillActivityGoods>lambdaQuery().eq(SeckillActivityGoods::getActivityId, activityId));
        List<SeckillActivityGoodsVo> activityGoodsVos = BeanUtil.copyToList(activityGoods, SeckillActivityGoodsVo.class);

        // 多规格商品
        if (info.getGoodsRule().equals(2)) {

            List<GoodsRuleExtend> goodsRuleExtends = goodsRuleExtendMapper.selectList(Wrappers
                    .<GoodsRuleExtend>lambdaQuery().eq(GoodsRuleExtend::getGoodsId, info.getGoodsId()));
            Map<String, Integer> sku2Stock = goodsRuleExtends.stream().collect(Collectors.toMap(GoodsRuleExtend::getSku, GoodsRuleExtend::getStock));

            for (SeckillActivityGoodsVo seckillActivityGoods : activityGoodsVos) {
                Integer stock = sku2Stock.get(seckillActivityGoods.getSku());
                seckillActivityGoods.setGoodsStock((stock == null ? 0 : stock));
                
                // 处理图片格式，确保前端能正确显示
                String image = seckillActivityGoods.getImage();
                if (image != null && !image.startsWith("http")) {
                    // 如果是JSON格式，转换为完整URL
                    try {
                        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
                        GoodsImageItemVo imageItem = JSONUtil.toBean(image, GoodsImageItemVo.class);
                        String fullUrl = storeDomain.get(imageItem.getType()) + imageItem.getPath();
                        seckillActivityGoods.setImage(fullUrl);
                    } catch (Exception e) {
                        // 如果解析失败，保持原值
                    }
                }
            }

        } else { // 单规格商品

            Goods goodsInfo = goodsMapper.selectById(info.getGoodsId());
            for (SeckillActivityGoodsVo seckillActivityGoods : activityGoodsVos) {
                seckillActivityGoods.setGoodsStock(goodsInfo.getStock());
                
                // 处理图片格式，确保前端能正确显示
                String image = seckillActivityGoods.getImage();
                if (image != null && !image.startsWith("http")) {
                    // 如果是JSON格式，转换为完整URL
                    try {
                        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
                        GoodsImageItemVo imageItem = JSONUtil.toBean(image, GoodsImageItemVo.class);
                        String fullUrl = storeDomain.get(imageItem.getType()) + imageItem.getPath();
                        seckillActivityGoods.setImage(fullUrl);
                    } catch (Exception e) {
                        // 如果解析失败，保持原值
                    }
                }
            }
        }

        return activityGoodsVos;
    }

    /**
     * 删除秒杀
     * @param activityId Integer
     */
    @Override
    public void delSeckill(Integer activityId) {

        SeckillActivity info = seckillActivityMapper.selectById(activityId);
        List<SeckillActivityGoods> activityGoodsList = seckillActivityGoodsMapper.selectList(Wrappers.
                <SeckillActivityGoods>lambdaQuery().eq(SeckillActivityGoods::getActivityId, activityId));

        SeckillTime startHourInfo = seckillTimeMapper.selectOne(Wrappers.
                <SeckillTime>lambdaQuery().eq(SeckillTime::getId, info.getSeckillTimeId()).last("limit 1"));
        List<Integer> startHourList = new LinkedList<>();
        Integer startHour = startHourInfo.getStartHour();
        for (int i = 0; i < startHourInfo.getContinueHour(); i++) {
            startHourList.add(startHour + i);
        }

        // 限制进行中的活动不得更改，防止数据错乱
        if (info.getStartTime().isBefore(ToolUtils.nowDateTime())
                && info.getEndTime().isAfter(ToolUtils.nowDateTime())
                && startHourList.contains(ToolUtils.nowDateTime().getHour())) {

            throw new BusinessException("该活动正在进行中，不可删除");
        }

        // 移除旧的key
        for (SeckillActivityGoods goods : activityGoodsList) {
            String redisKey = "seckill:" + goods.getActivityId() + ":" + goods.getSku();
            redisTemplate.delete(redisKey);
        }

        String limitRedisKey = "seckill_limit:" + info.getId();
        redisTemplate.delete(limitRedisKey);

        seckillActivityMapper.deleteById(activityId);

        seckillActivityGoodsMapper.delete(Wrappers.<SeckillActivityGoods>lambdaQuery()
                .eq(SeckillActivityGoods::getActivityId, activityId));
    }

    /**
     * 检测参数
     * @param validate SeckillAddValidate
     */
    private void checkParam(SeckillAddValidate validate) {

        if (validate.getTotalBuyNum() < validate.getOnceBuyNum()) {
            throw new BusinessException("购买总是限制不得小于单次购买限制");
        }

        if (ToolUtils.time2LocalDateTime(validate.getActivityTime().get(1)).isBefore(ToolUtils.nowDateTime())) {
            throw new BusinessException("活动结束日期有误，已经过期");
        }

        // 单规格
        if (validate.getGoodsRule().equals(1)) {

            if (validate.getSeckillPrice() == null || (validate.getSeckillPrice().compareTo(BigDecimal.ZERO) < 0)) {
                throw new BusinessException("选择的规格，秒杀价应大于等于0");
            }

            if (validate.getStock() == null || validate.getStock() < 0) {
                throw new BusinessException("选择的规格，限量应该大于等于0");
            }

            if (validate.getStock() > validate.getGoodsStock()) {
                throw new BusinessException("限量库存不得大于商品库存");
            }
        } else { // 多规格

            for (SeckillAddValidate.FinalItem item : validate.getFinalData()) {

                if (item.getSeckillPrice() == null || item.getSeckillPrice().compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException("选择的规格，秒杀价应大于等于0");
                }

                if (item.getStock() == null || item.getStock() < 0) {
                    throw new BusinessException("选择的规格，限量应该大于等于0");
                }

                if (item.getStock() > item.getGoodsStock()) {
                    throw new BusinessException("限量库存不得大于商品库存");
                }
            }
        }
    }

    /**
     * 处理数据
     * @param validate SeckillEditValidate
     * @param mode String
     */
    private void dealSeckillActivity(SeckillEditValidate validate, String mode) {

        // 活动结束时间 - 当前时间 获取该活动的有效期
        long ttl = ToolUtils.time2LocalDateTime(validate.getActivityTime().get(1)).atZone(ZoneId.systemDefault()).toEpochSecond()
                - Instant.now().getEpochSecond() + 60 * 5;

        SeckillActivity seckillActivity = new SeckillActivity();
        BeanUtils.copyProperties(validate, seckillActivity);
        // 获取商品主图
        Goods goods = goodsMapper.selectById(validate.getGoodsId());
        List<GoodsImageItemVo> sliderImages = JSONUtil.toList(goods.getSliderImage(),  GoodsImageItemVo.class);
        seckillActivity.setPic(JSONUtil.toJsonStr(sliderImages.get(0)));
        seckillActivity.setStartTime(ToolUtils.time2LocalDateTime(validate.getActivityTime().get(0)));
        seckillActivity.setEndTime(ToolUtils.time2LocalDateTime(validate.getActivityTime().get(1)));
        seckillActivity.setStatus(validate.getIsOpen().equals(1) ? 2 : 1);
        seckillActivity.setCreateTime(ToolUtils.nowDateTime());

        if (mode.equals("add")) {
            seckillActivityMapper.insert(seckillActivity);
        }

        // 活动商品
        List<SeckillActivityGoods> activityGoods = new ArrayList<>();
        BigDecimal originalPrice = BigDecimal.ZERO;
        Integer stock = 0;
        BigDecimal seckillPrice = BigDecimal.ZERO;

        // 单规格商品
        if (validate.getGoodsRule().equals(1)) {

            SeckillActivityGoods seckillActivityGoods = new SeckillActivityGoods();
            seckillActivityGoods.setActivityId(seckillActivity.getId());
            seckillActivityGoods.setGoodsId(validate.getGoodsId());
            // 处理图片格式，确保与activity表pic字段格式一致
            String image = validate.getPic();
            if (image != null && image.startsWith("http")) {
                // 如果是完整URL，需要转换为JSON格式
                Map<String, String> storeDomain = configHelper.getStoreUrlMap();
                for (Map.Entry<String, String> entry : storeDomain.entrySet()) {
                    String domain = entry.getValue();
                    if (image.startsWith(domain)) {
                        String path = image.substring(domain.length());
                        image = JSONUtil.toJsonStr(Map.of("type", entry.getKey(), "path", path));
                        break;
                    }
                }
            }
            seckillActivityGoods.setImage(image);
            seckillActivityGoods.setGoodsPrice(validate.getGoodsPrice());
            seckillActivityGoods.setSeckillPrice(validate.getSeckillPrice());
            seckillActivityGoods.setStock(validate.getStock());
            seckillActivityGoods.setSales(0);
            seckillActivityGoods.setCreateTime(ToolUtils.nowDateTime());

            activityGoods.add(seckillActivityGoods);

            originalPrice = validate.getGoodsPrice();
            stock += validate.getStock();
            seckillPrice = validate.getSeckillPrice();

            String redisKey = "seckill:" + seckillActivity.getId();
            redisTemplate.delete(redisKey);
            redisTemplate.opsForValue().set(redisKey, validate.getStock(), ttl, TimeUnit.SECONDS);
        } else { // 多规格商品

            // 用户勾选的规格
            Map<Integer, List<String>> selectedRules = new HashMap<>();
            for (SeckillAddValidate.FinalItem item : validate.getFinalData()) {

                String sku = String.join("※", item.getSku());
                SeckillActivityGoods seckillActivityGoods = new SeckillActivityGoods();
                seckillActivityGoods.setActivityId(seckillActivity.getId());
                seckillActivityGoods.setSku(sku);
                seckillActivityGoods.setGoodsId(item.getGoodsId());
                // 处理图片格式，确保与activity表pic字段格式一致
                String image = item.getImage();
                if (image != null && image.startsWith("http")) {
                    // 如果是完整URL，需要转换为JSON格式
                    Map<String, String> storeDomain = configHelper.getStoreUrlMap();
                    for (Map.Entry<String, String> entry : storeDomain.entrySet()) {
                        String domain = entry.getValue();
                        if (image.startsWith(domain)) {
                            String path = image.substring(domain.length());
                            image = JSONUtil.toJsonStr(Map.of("type", entry.getKey(), "path", path));
                            break;
                        }
                    }
                }
                seckillActivityGoods.setImage(image);
                seckillActivityGoods.setGoodsPrice(item.getGoodsPrice());
                seckillActivityGoods.setSeckillPrice(item.getSeckillPrice());
                seckillActivityGoods.setStock(item.getStock());
                seckillActivityGoods.setSales(0);
                seckillActivityGoods.setCreateTime(ToolUtils.nowDateTime());

                activityGoods.add(seckillActivityGoods);

                // 过滤勾选的规格
                for (int i = 0; i < item.getSku().size(); i++) {

                    List<String> skuRes = selectedRules.get(i);
                    if (skuRes == null) {
                        skuRes = new ArrayList<>();
                        skuRes.add(item.getSku().get(i));
                    } else {
                        skuRes.add(item.getSku().get(i));
                    }

                    selectedRules.put(i, skuRes);
                }

                originalPrice = item.getGoodsPrice();
                stock += item.getStock();
                seckillPrice = item.getSeckillPrice();
                String redisKey = "seckill:" + seckillActivity.getId() + ":" + sku;
                redisTemplate.delete(redisKey);
                redisTemplate.opsForValue().set(redisKey, item.getStock(), ttl, TimeUnit.SECONDS);
            }

            // 选中的规格
            List<GoodsAddValidate.RuleItem> selectedRuleList = new LinkedList<>();
            // 原始规格与选中的规格取交集，获取最终用户选择的规格
            for (int i = 0; i < validate.getRule().size(); i++) {

                validate.getRule().get(i).setItem(
                        validate.getRule().get(i).getItem().stream()
                                .filter(selectedRules.get(i)::contains)
                                .collect(Collectors.toList())
                );
                selectedRuleList.add(validate.getRule().get(i));
            }

            SeckillActivity updateSeckill = new SeckillActivity();
            updateSeckill.setId(seckillActivity.getId());
            updateSeckill.setSeckillGoodsRule(JSONUtil.toJsonStr(selectedRuleList));

            seckillActivityMapper.updateById(updateSeckill);
        }

        // 写入活动商品
        if (!CollectionUtils.isEmpty(activityGoods)) {

            if (mode.equals("edit")) {
                seckillActivityGoodsMapper.delete(Wrappers.<SeckillActivityGoods>lambdaQuery()
                        .eq(SeckillActivityGoods::getActivityId, seckillActivity.getId()));
            }

            seckillActivityGoodsMapper.insertBatch(activityGoods);
        }

        // 设置单次购买数量限制
        String limitRedisKey = "seckill_limit:" + seckillActivity.getId();
        SeckillTime startHourInfo = seckillTimeMapper.selectOne(Wrappers.
                <SeckillTime>lambdaQuery().eq(SeckillTime::getId, validate.getSeckillTimeId()).last("limit 1"));

        List<Integer> startHourList = new LinkedList<>();
        Integer startHour = startHourInfo.getStartHour();
        for (int i = 0; i < startHourInfo.getContinueHour(); i++) {
            startHourList.add(startHour + i);
        }
        redisTemplate.delete(limitRedisKey);
        redisTemplate.opsForValue().set(limitRedisKey, JSONUtil.toJsonStr(SeckillLimitVo.builder()
                .onceBuyNum(validate.getOnceBuyNum())
                .totalBuyNum(validate.getTotalBuyNum())
                .startTime(validate.getActivityTime().get(0))
                .endTime(validate.getActivityTime().get(1))
                .startHour(startHourList)
                .build()), ttl, TimeUnit.SECONDS);

        // 更新数据
        SeckillActivity seckillActivityFinal = new SeckillActivity();
        BeanUtils.copyProperties(validate, seckillActivityFinal);
        seckillActivityFinal.setId(seckillActivity.getId());
        seckillActivityFinal.setPic(seckillActivity.getPic());
        seckillActivityFinal.setOriginalPrice(originalPrice);
        seckillActivityFinal.setStock(stock);
        seckillActivityFinal.setSeckillPrice(seckillPrice);

        seckillActivityMapper.updateById(seckillActivityFinal);
    }
}
