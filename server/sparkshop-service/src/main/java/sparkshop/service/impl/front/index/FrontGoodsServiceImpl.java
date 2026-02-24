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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.goods.*;
import sparkshop.service.entity.order.OrderComment;
import sparkshop.service.entity.user.UserCollection;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.index.IFrontGoodsService;
import sparkshop.service.mapper.goods.*;
import sparkshop.service.mapper.order.OrderCommentMapper;
import sparkshop.service.mapper.user.UserCollectionMapper;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.front.goods.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class FrontGoodsServiceImpl implements IFrontGoodsService {

    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private GoodsAttrMapper goodsAttrMapper;
    
    @Autowired
    private GoodsContentMapper goodsContentMapper;
    
    @Autowired
    private GoodsRuleMapper goodsRuleMapper;
    
    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;
    
    @Autowired
    private OrderCommentMapper orderCommentMapper;

    @Autowired
    private UserCollectionMapper userCollectionMapper;

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private ImagesHelper imagesHelper;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return GoodsDetailResponseVo
     */
    @Override
    public GoodsDetailResponseVo getGoodsDetail(Integer id) {
        // 查询商品基本信息
        Goods goods = goodsMapper.selectOne(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getId, id)
                .eq(Goods::getIsShow, 1)
                .eq(Goods::getIsDel, 2));
        
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 构建商品详情
        GoodsDetailVo goodsDetail = new GoodsDetailVo();
        goodsDetail.setName(goods.getName());
        goodsDetail.setSpec(goods.getSpec());
        goodsDetail.setPrice(goods.getPrice().toString());
        goodsDetail.setSales(goods.getSales());

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        List<GoodsImageItemVo> imagesList = imagesHelper.getGoodsImageList(goods.getSliderImage(), storeDomain);
        List<String> sliderImages = imagesList.stream().map(GoodsImageItemVo::getPath).toList();
        goodsDetail.setSliderImage(sliderImages);

        goodsDetail.setStock(goods.getStock());
        goodsDetail.setUnit(goods.getUnit());
        goodsDetail.setViews(goods.getViews());
        goodsDetail.setOriginalPrice(goods.getOriginalPrice().toString());
        goodsDetail.setType(goods.getType());
        
        // 查询商品属性
        List<GoodsAttr> goodsAttrList = goodsAttrMapper.selectList(
                new LambdaQueryWrapper<GoodsAttr>()
                        .eq(GoodsAttr::getGoodsId, id)
                        .orderByAsc(GoodsAttr::getId));
        
        List<GoodsAttrVo> goodsAttr = new ArrayList<>();
        for (GoodsAttr attr : goodsAttrList) {
            GoodsAttrVo attrVo = new GoodsAttrVo();
            attrVo.setName(attr.getName());
            attrVo.setValue(attr.getValue());
            goodsAttr.add(attrVo);
        }
        
        // 查询商品内容
        GoodsContent goodsContent = goodsContentMapper.selectOne(
                new LambdaQueryWrapper<GoodsContent>()
                        .eq(GoodsContent::getGoodsId, id));
        
        GoodsContentVo goodsContentVo = null;
        if (goodsContent != null) {
            goodsContentVo = new GoodsContentVo();
            goodsContentVo.setId(goodsContent.getId());
            goodsContentVo.setGoodsId(goodsContent.getGoodsId());
            goodsContentVo.setContent(goodsContent.getContent());
        }
        
        // 查询商品规格
        GoodsRule goodsRule = goodsRuleMapper.selectOne(
                new LambdaQueryWrapper<GoodsRule>()
                        .eq(GoodsRule::getGoodsId, id));
        
        GoodsRuleVo goodsRuleVo = null;
        List<GoodsRuleExtendVo> goodsRuleMapList = new ArrayList<>();
        if (goodsRule != null && goodsRule.getRule() != null) {
            goodsRuleVo = new GoodsRuleVo();
            goodsRuleVo.setId(goodsRule.getId());
            goodsRuleVo.setGoodsId(goodsRule.getGoodsId());
            goodsRuleVo.setRule(parseJsonToObject(goodsRule.getRule()));
            
            // 查询规格具体数据
            List<GoodsRuleExtend> goodsRuleExtendList = goodsRuleExtendMapper.selectList(
                    new LambdaQueryWrapper<GoodsRuleExtend>()
                            .eq(GoodsRuleExtend::getGoodsId, id)
                            .ge(GoodsRuleExtend::getStock, 0)
                            .orderByAsc(GoodsRuleExtend::getId));
            
            for (GoodsRuleExtend ruleExtend : goodsRuleExtendList) {
                GoodsRuleExtendVo ruleExtendVo = new GoodsRuleExtendVo();
                ruleExtendVo.setSku(ruleExtend.getSku());
                ruleExtendVo.setStock(ruleExtend.getStock());
                ruleExtendVo.setPrice(ruleExtend.getPrice().toString());
                ruleExtendVo.setImage(imagesHelper.getGoodsLogoStr(ruleExtend.getImage(), storeDomain));
                ruleExtendVo.setOriginalPrice(ruleExtend.getOriginalPrice().toString());
                goodsRuleMapList.add(ruleExtendVo);
            }
        }
        
        // 增加浏览量
        goods.setViews(goods.getViews() + 1);
        goodsMapper.updateById(goods);
        
        // 查询评价
        List<OrderComment> comments = orderCommentMapper.selectList(
                new LambdaQueryWrapper<OrderComment>()
                        .eq(OrderComment::getGoodsId, id)
                        .select(OrderComment::getType));
        
        int commentTotal = comments.size();
        int goodCount = 0;
        for (OrderComment comment : comments) {
            if (comment.getType() <= 2) {
                goodCount++;
            }
        }
        
        int goodPercent = commentTotal == 0 ? 100 : (int) Math.ceil((double) goodCount / commentTotal * 100);
        
        // 检查是否收藏
        boolean favorite = false;
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo != null) {
            UserCollection collection = userCollectionMapper.selectOne(
                 new LambdaQueryWrapper<UserCollection>()
                     .eq(UserCollection::getGoodsId, id)
                     .eq(UserCollection::getUserId, userInfo.getId()));
            favorite = collection != null;
        }
        
        // 构建返回数据
        GoodsDetailResponseVo response = new GoodsDetailResponseVo();
        response.setGoodsDetail(goodsDetail);
        response.setGoodsAttr(goodsAttr);
        response.setGoodsContent(goodsContentVo);
        response.setGoodsRule(goodsRuleVo);
        response.setGoodsRuleMap(goodsRuleMapList);
        response.setCommentTotal(commentTotal);
        response.setGoodPercent(goodPercent);
        response.setFavorite(favorite);
        
        return response;
    }

    /**
     * 获取商品规格详情
     * @param goodsId 商品ID
     * @param sku SKU
     * @return GoodsRuleDetailResponseVo
     */
    @Override
    public GoodsRuleDetailResponseVo getGoodsRuleDetail(Integer goodsId, String sku) {
        // 查询规格详情
        GoodsRuleExtend goodsRuleExtend = goodsRuleExtendMapper.selectOne(
                new LambdaQueryWrapper<GoodsRuleExtend>()
                        .eq(GoodsRuleExtend::getGoodsId, goodsId)
                        .eq(GoodsRuleExtend::getSku, sku));
        
        if (goodsRuleExtend == null) {
            throw new BusinessException("规格错误");
        }
        
        // 获取店铺域名配置，用于处理图片路径
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        
        // 构建响应数据
        GoodsRuleDetailResponseVo response = new GoodsRuleDetailResponseVo();
        response.setId(goodsRuleExtend.getId());
        response.setGoodsId(goodsRuleExtend.getGoodsId());
        response.setSku(goodsRuleExtend.getSku());
        response.setStock(goodsRuleExtend.getStock());
        response.setOriginalPrice(String.format("%.2f", goodsRuleExtend.getOriginalPrice()));
        response.setPrice(String.format("%.2f", goodsRuleExtend.getPrice()));
        response.setImage(imagesHelper.getGoodsLogoStr(goodsRuleExtend.getImage(), storeDomain));
        response.setSpu(goodsRuleExtend.getSpu());
        
        return response;
    }

    /**
     * 解析JSON字符串为对象
     */
    private List<Object> parseJsonToObject(String jsonStr) {
        if (jsonStr == null || jsonStr.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(jsonStr, new TypeReference<List<Object>>() {});
        } catch (Exception e) {
            // 解析失败返回空列表
            return new ArrayList<>();
        }
    }

    /**
     * 根据分类ID获取商品列表
     * @param queryVo 查询参数
     * @return GoodsByCateResponseVo
     */
    @Override
    public PageResult<GoodsByCateItemVo> getGoodsByCate(GoodsByCateQueryVo queryVo) {
        // 构建查询条件
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goods::getCateId, queryVo.getCateId())
                .eq(Goods::getIsShow, 1)
                .eq(Goods::getIsDel, 2)
                .select(Goods::getId, Goods::getName, Goods::getSliderImage,
                        Goods::getSales, Goods::getPrice, Goods::getOriginalPrice);

        // 处理排序
        if (queryVo.getOrderBySales() != null && queryVo.getOrderBySales() == 1) {
            queryWrapper.orderByDesc(Goods::getSales);
        } else if (queryVo.getOrderByPrice() != null) {
            if (queryVo.getOrderByPrice() == 1) {
                queryWrapper.orderByAsc(Goods::getPrice);
            } else if (queryVo.getOrderByPrice() == 2) {
                queryWrapper.orderByDesc(Goods::getPrice);
            }
        } else {
            queryWrapper.orderByDesc(Goods::getId);
        }

        // 分页查询
        long pageNo = queryVo.getPage() != null ? queryVo.getPage() : 1;
        long pageSize = queryVo.getLimit() != null ? queryVo.getLimit() : 10;
        
        Page<Goods> pageParam = new Page<>(pageNo, pageSize);
        Page<Goods> pageResult = goodsMapper.selectPage(pageParam, queryWrapper);

        // 获取店铺域名配置，用于处理图片路径
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();

        List<GoodsByCateItemVo> goodsList = new ArrayList<>();
        for (Goods goods : pageResult.getRecords()) {
            GoodsByCateItemVo item = new GoodsByCateItemVo();
            item.setId(goods.getId());
            item.setName(goods.getName());
            
            // 处理轮播图
            item.setSliderImage(imagesHelper.getGoodsLogoByString(goods.getSliderImage(), storeDomain));
            
            item.setSales(goods.getSales());
            item.setPrice(goods.getPrice().toString());
            item.setOriginalPrice(goods.getOriginalPrice().toString());
            
            goodsList.add(item);
        }
        
        // 使用PageResult构建分页信息
        return PageResult.iPageHandle(
            pageResult.getTotal(),
            pageNo,
            pageSize,
            goodsList
        );
    }
}
