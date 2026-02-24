// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.index;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.enums.YesNoEnum;
import sparkshop.service.entity.article.Article;
import sparkshop.service.entity.coupon.Coupon;
import sparkshop.service.entity.coupon.CouponReceiveLog;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.seckill.SeckillActivity;
import sparkshop.service.entity.seckill.SeckillTime;
import sparkshop.service.entity.website.WebsiteSlider;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.index.IIndexService;
import sparkshop.service.mapper.article.ArticleMapper;
import sparkshop.service.mapper.coupon.CouponMapper;
import sparkshop.service.mapper.coupon.CouponReceiveLogMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.seckill.SeckillActivityMapper;
import sparkshop.service.mapper.seckill.SeckillTimeMapper;
import sparkshop.service.mapper.website.WebsiteSliderMapper;
import sparkshop.service.vo.front.index.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IndexServiceImpl implements IIndexService {

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private WebsiteSliderMapper websiteSliderMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponReceiveLogMapper couponReceiveLogMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private SeckillTimeMapper seckillTimeMapper;

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    /**
     * 获取首页数据
     * @return IndexDataVo
     */
    @Override
    public IndexDataVo getIndexData() {

        Map<String, String> baseConf = configHelper.get("diy");
        IndexDataVo vo = new IndexDataVo();
        vo.setDiyBg(baseConf.get("miniapp_home_bg_diy"));
        vo.setDiyData(baseConf.get("miniapp_home_diy"));
        vo.setStoreDomain(configHelper.getStoreUrlMap());

        // 基础数据
        Map<String, String> configData = configHelper.get("base");
        vo.setCopyright(configData.get("icp_no"));

        return vo;
    }

    /**
     * 获取首页幻灯
     * @param position Integer
     * @return List<WebsiteSlider>
     */
    @Override
    public List<WebsiteSlider> getSlider(Integer position) {

        List<WebsiteSlider> sliderList = websiteSliderMapper.selectList(Wrappers.<WebsiteSlider>lambdaQuery()
                .eq(WebsiteSlider::getPosition, position).orderByDesc(WebsiteSlider::getSort));

        Map<String, String> domain = configHelper.getStoreUrlMap();
        for (WebsiteSlider slider : sliderList) {
            slider.setPicUrl(imagesHelper.getGoodsLogoStr(slider.getPicUrl(), domain));
        }

        return sliderList;
    }

    /**
     * 获取首页商品列表
     * @param queryVo GoodsListQueryVo
     * @return List<GoodsListVo>
     */
    @Override
    public List<GoodsListVo> getGoodsList(GoodsListQueryVo queryVo) {

        LambdaQueryWrapper<Goods> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.select(Goods::getId, Goods::getName, Goods::getPrice, Goods::getOriginalPrice, Goods::getSliderImage, Goods::getSales);
        queryWrapper.eq(Goods::getIsDel, 2);
        queryWrapper.eq(Goods::getIsShow, 1);

        if (queryVo.getCateId() != null) {
            queryWrapper.eq(Goods::getCateId, queryVo.getCateId());
        }

        if (queryVo.getSortType().equals("price")) {
            queryWrapper.orderByDesc(Goods::getPrice);
        } else if (queryVo.getSortType().equals("sales")) {
            queryWrapper.orderByDesc(Goods::getSales);
        } else {
            queryWrapper.orderByDesc(Goods::getId);
        }
        queryWrapper.last("limit " + queryVo.getNum());

        List<Goods> goodsList = goodsMapper.selectList(queryWrapper);
        List<GoodsListVo> voList = BeanUtil.copyToList(goodsList, GoodsListVo.class);

        Map<String, String> domain = configHelper.getStoreUrlMap();
        for (GoodsListVo vo : voList) {
            vo.setSliderImage(imagesHelper.getGoodsLogoByString(vo.getSliderImage(), domain));
        }

        return voList;
    }

    /**
     * 获取首页优惠券列表
     * @return List<CouponListVo>
     */
    @Override
    public List<CouponListVo> getCouponList() {
        LambdaQueryWrapper<Coupon> queryWrapper = Wrappers.lambdaQuery();
        
        // 查询有效优惠券：状态为1(进行中)且未过期
        queryWrapper.eq(Coupon::getStatus, YesNoEnum.YES.getCode());
        
        // 检查有效期类型
        LocalDateTime now = LocalDateTime.now();
        queryWrapper.and(wrapper ->
            wrapper.and(w -> w.eq(Coupon::getValidityType, YesNoEnum.YES.getCode())
                    .le(Coupon::getStartTime, now)
                    .ge(Coupon::getEndTime, now))
            .or(w -> w.eq(Coupon::getValidityType, YesNoEnum.NO.getCode()))
        );

        // 检查是否还有剩余数量
        queryWrapper.and(wrapper ->
            wrapper.and(w -> w.eq(Coupon::getIsLimitNum, YesNoEnum.NO.getCode()))
            .or(w -> w.eq(Coupon::getIsLimitNum, YesNoEnum.YES.getCode())
                    .apply("received_num < total_num"))
        );

        // 限制最多10个
        queryWrapper.last("LIMIT 3");
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Coupon::getCreateTime);
        
        List<Coupon> couponList = couponMapper.selectList(queryWrapper);
        List<CouponListVo> voList = BeanUtil.copyToList(couponList, CouponListVo.class);
        
        // 获取当前登录用户信息
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        
        // 如果用户已登录，查询用户领取记录
        Map<Integer, Integer> userCouponCountMap = new HashMap<>();
        if (userInfo != null) {
            // 查询用户已领取的当前优惠券数量
            LambdaQueryWrapper<CouponReceiveLog> receiveLogWrapper = Wrappers.lambdaQuery();
            receiveLogWrapper.eq(CouponReceiveLog::getUserId, userInfo.getId());
            receiveLogWrapper.select(CouponReceiveLog::getCouponId);
            List<Integer> couponIds = voList.stream().map(CouponListVo::getId).toList();
            receiveLogWrapper.in(CouponReceiveLog::getCouponId, couponIds);
            
            List<CouponReceiveLog> receiveLogs = couponReceiveLogMapper.selectList(receiveLogWrapper);
            for (CouponReceiveLog log : receiveLogs) {
                userCouponCountMap.put(log.getCouponId(),
                    userCouponCountMap.getOrDefault(log.getCouponId(), 0) + 1);
            }
        }
        
        // 设置每个优惠券的用户领取状态
        for (CouponListVo vo : voList) {
            if (userInfo != null) {
                // 用户已领取数量
                Integer userReceivedCount = userCouponCountMap.getOrDefault(vo.getId(), 0);
                // 是否已领取
                vo.setIsReceived(userReceivedCount >= vo.getMaxReceiveNum() ? 1 : 2);
            } else {
                vo.setIsReceived(2); // 未领取
            }
        }
        
        return voList;
    }

    /**
     * 获取文章列表
     * @param cateId Integer 分类ID
     * @param num Integer 数量
     * @return List<ArticleListVo>
     */
    @Override
    public List<ArticleListVo> getArticleList(Integer cateId, Integer num) {
        LambdaQueryWrapper<Article> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.select(
                Article::getId,
                Article::getTitle,
                Article::getImg,
                Article::getDesc,
                Article::getViews,
                Article::getCreateTime
        );
        
        if (cateId != null && cateId > 0) {
            queryWrapper.eq(Article::getCateId, cateId);
        }
        
        queryWrapper.orderByDesc(Article::getId);
        queryWrapper.last("limit " + (num != null && num > 0 ? num : 10));
        
        List<Article> articleList = articleMapper.selectList(queryWrapper);
        List<ArticleListVo> voList = BeanUtil.copyToList(articleList, ArticleListVo.class);
        
        Map<String, String> domain = configHelper.getStoreUrlMap();
        for (ArticleListVo vo : voList) {
            if (vo.getImg() != null && !vo.getImg().isEmpty()) {
                vo.setImg(imagesHelper.getGoodsLogoStr(vo.getImg(), domain));
            }
        }
        
        return voList;
    }

    /**
     * 获取秒杀首页数据
     * @return SeckillHomeDataVo
     */
    @Override
    public SeckillHomeDataVo getSeckillHomeData() {
        // 获取当前小时
        int nowHour = java.time.LocalDateTime.now().getHour();
        
        // 查询所有有效的秒杀时间段
        LambdaQueryWrapper<SeckillTime> timeQueryWrapper = Wrappers.lambdaQuery();
        timeQueryWrapper.eq(SeckillTime::getStatus, 1)
                .orderByAsc(SeckillTime::getStartHour);
        List<SeckillTime> timeList = seckillTimeMapper.selectList(timeQueryWrapper);
        
        // 查找当前时间所在的秒杀时间段
        Integer seckillTimeId = 0;
        int seckillHour = 0;
        int continueHour = 0;
        
        for (SeckillTime time : timeList) {
            // 检查当前小时是否在该时间段内
            for (int i = 0; i < time.getContinueHour(); i++) {
                int hourInTimeSlot = time.getStartHour() + i;
                if (hourInTimeSlot == nowHour) {
                    seckillTimeId = time.getId();
                    seckillHour = time.getStartHour();
                    continueHour = time.getContinueHour();
                    break;
                }
            }
            if (seckillTimeId > 0) {
                break;
            }
        }
        
        // 计算距离结束还剩多少秒
        long leftSeconds = 0;
        if (seckillTimeId > 0) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime endTime = now
                    .withHour(seckillHour)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0)
                    .plusHours(continueHour);
            
            // 如果结束时间已经过了，则设置为0
            if (endTime.isBefore(now)) {
                leftSeconds = 0L;
            } else {
                leftSeconds = java.time.Duration.between(now, endTime).getSeconds();
            }
        }
        
        // 查询当前时间段的秒杀商品
        LambdaQueryWrapper<SeckillActivity> activityQueryWrapper = Wrappers.lambdaQuery();
        activityQueryWrapper.select(
                SeckillActivity::getId,
                SeckillActivity::getGoodsId,
                SeckillActivity::getGoodsRule,
                SeckillActivity::getPic,
                SeckillActivity::getName,
                SeckillActivity::getOriginalPrice,
                SeckillActivity::getSeckillPrice,
                SeckillActivity::getStock,
                SeckillActivity::getSales
        );
        activityQueryWrapper.eq(SeckillActivity::getStatus, 2)
                .eq(SeckillActivity::getIsOpen, 1)
                .eq(seckillTimeId > 0, SeckillActivity::getSeckillTimeId, seckillTimeId)
                .lt(SeckillActivity::getStartTime, java.time.LocalDateTime.now())
                .gt(SeckillActivity::getEndTime, java.time.LocalDateTime.now())
                .last("LIMIT 3");
        
        List<SeckillActivity> seckillActivities = seckillActivityMapper.selectList(activityQueryWrapper);
        
        // 转换为VO对象
        List<SeckillHomeDataVo.SeckillGoodsVo> seckillGoodsList = new java.util.ArrayList<>();
        Map<String, String> domain = configHelper.getStoreUrlMap();
        
        for (SeckillActivity activity : seckillActivities) {
            SeckillHomeDataVo.SeckillGoodsVo goodsVo = new SeckillHomeDataVo.SeckillGoodsVo();
            goodsVo.setId(activity.getId());
            goodsVo.setGoodsId(activity.getGoodsId());
            goodsVo.setGoodsRule(activity.getGoodsRule());
            goodsVo.setPic(activity.getPic());
            goodsVo.setName(activity.getName());
            goodsVo.setOriginalPrice(activity.getOriginalPrice());
            goodsVo.setSeckillPrice(activity.getSeckillPrice());
            goodsVo.setStock(activity.getStock());
            goodsVo.setSales(activity.getSales());
            
            // 处理图片URL
            if (goodsVo.getPic() != null && !goodsVo.getPic().isEmpty()) {
                goodsVo.setPic(imagesHelper.getGoodsLogoStr(goodsVo.getPic(), domain));
            }
            
            seckillGoodsList.add(goodsVo);
        }
        
        // 构建返回对象
        SeckillHomeDataVo result = new SeckillHomeDataVo();
        result.setList(seckillGoodsList);
        result.setSeckillHour(seckillHour);
        result.setContinueHour(continueHour);
        result.setLeftSeconds(leftSeconds);
        
        return result;
    }

    /**
     * 获取商城配置
     * @return IndexConfVo
     */
    @Override
    public IndexConfVo getMarketingConfig(Integer goodsId) {

        IndexConfVo configVo = new IndexConfVo();
        // 会员等级折扣
        Map<String, String> userLevelMap = configHelper.get("shop_user_level");
        configVo.setUserVip((userLevelMap.get("user_level_open").equals("1")) ? 1 : 0);
        // 优惠券是否开启
        configVo.setCoupon(1);
        // 开源版不开启
        configVo.setAgent(0);

        return configVo;
    }

    /**
     * 搜索商品
     * @param queryVo SearchQueryVo
     * @return SearchResultVo
     */
    @Override
    public SearchResultVo searchGoods(SearchQueryVo queryVo) {
        // 设置分页参数
        long pageNo = queryVo.getPage() != null ? queryVo.getPage() : 1;
        long pageSize = queryVo.getLimit() != null ? queryVo.getLimit() : 10;
        
        // 构建查询条件
        LambdaQueryWrapper<Goods> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.select(Goods::getId, Goods::getName, Goods::getSliderImage, Goods::getSales, Goods::getPrice, Goods::getOriginalPrice);
        queryWrapper.eq(Goods::getIsDel, 2); // 未删除
        queryWrapper.eq(Goods::getIsShow, 1); // 已上架
        
        // 添加关键词搜索条件
        if (queryVo.getKeywords() != null && !queryVo.getKeywords().isEmpty()) {
            queryWrapper.like(Goods::getName, queryVo.getKeywords());
        }
        
        queryWrapper.orderByDesc(Goods::getId);
        
        // 执行分页查询
        Page<Goods> pageResult = goodsMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        List<Goods> goodsList = pageResult.getRecords();
        
        // 转换为VO对象
        List<GoodsListVo> voList = BeanUtil.copyToList(goodsList, GoodsListVo.class);
        
        // 处理图片URL
        Map<String, String> domain = configHelper.getStoreUrlMap();
        for (GoodsListVo vo : voList) {
            // 设置sliderImage
            vo.setSliderImage(imagesHelper.getGoodsLogoByString(vo.getSliderImage(), domain));
            
            // 设置pic，取第一张图片
            if (vo.getSliderImage() != null && !vo.getSliderImage().isEmpty()) {
                String[] images = vo.getSliderImage().split(",");
                if (images.length > 0) {
                    vo.setPic(images[0]);
                }
            }
        }
        
        // 构建返回结果
        SearchResultVo result = new SearchResultVo();
        result.setData(voList);
        result.setTotal(pageResult.getTotal());
        result.setPage(pageNo);
        result.setLimit(pageSize);
        
        return result;
    }
}
