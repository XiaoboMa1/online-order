// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.cart;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.entity.cart.Cart;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.entity.goods.GoodsRuleExtend;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.FrontUserHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.front.cart.ICartService;
import sparkshop.service.mapper.cart.CartMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.mapper.goods.GoodsRuleExtendMapper;
import sparkshop.service.vo.common.ComQueryVo;
import sparkshop.service.vo.front.cart.AddCartRequestVo;
import sparkshop.service.vo.front.cart.AddCartResponseVo;
import sparkshop.service.vo.front.cart.CartListResponseVo;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartServiceImpl implements ICartService {

    @Autowired
    private FrontUserHelper frontUserHelper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private GoodsRuleExtendMapper goodsRuleExtendMapper;

    /**
     * 获取购物车数量
     * @return Integer
     */
    @Override
    public Long getCartNum() {

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            return 0L;
        }

        return cartMapper.selectCount(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userInfo.getId()));
    }

    /**
     * 添加购物车
     * @param requestVo 添加购物车请求参数
     * @return 添加购物车响应参数
     */
    @Override
    public AddCartResponseVo addCart(AddCartRequestVo requestVo) {
        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            throw new BusinessException(403, "用户未登录");
        }

        // 查询商品信息
        Goods goodsInfo = goodsMapper.selectById(requestVo.getGoodsId());
        if (goodsInfo == null || goodsInfo.getIsDel() != 2) {
            throw new BusinessException(-1, "该商品不存在");
        }

        // 多规格商品处理
        if (goodsInfo.getSpec() == 2) {
            return handleMultiSpecGoods(requestVo, userInfo, goodsInfo);
        } else {
            // 单规格商品处理
            return handleSingleSpecGoods(requestVo, userInfo, goodsInfo);
        }
    }

    /**
     * 处理多规格商品
     */
    private AddCartResponseVo handleMultiSpecGoods(AddCartRequestVo requestVo, UserSimpleDataVo userInfo, Goods goodsInfo) {
        // 构建SKU查询条件
        String sku = String.join("※", requestVo.getRule());
        
        // 查询规格信息
        GoodsRuleExtend ruleInfo = goodsRuleExtendMapper.selectOne(
            new LambdaQueryWrapper<GoodsRuleExtend>()
                .eq(GoodsRuleExtend::getGoodsId, requestVo.getGoodsId())
                .eq(GoodsRuleExtend::getSku, sku)
        );

        if (ruleInfo == null) {
            throw new BusinessException(-2, "该商品规格不存在");
        }

        if (ruleInfo.getStock() <= 0) {
            throw new BusinessException(-3, "该商品库存不足");
        }

        // 查询购物车中是否已有相同商品
        Cart existingCart = cartMapper.selectOne(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userInfo.getId())
                .eq(Cart::getGoodsId, requestVo.getGoodsId())
                .eq(Cart::getRuleId, ruleInfo.getId())
        );

        if (existingCart != null) {
            // 更新购物车中商品数量
            int newNum = existingCart.getGoodsNum() + requestVo.getNum();
            BigDecimal newTotalAmount = BigDecimal.valueOf(newNum).multiply(ruleInfo.getPrice());
            
            existingCart.setGoodsNum(newNum);
            existingCart.setTotalAmount(newTotalAmount);
            existingCart.setUpdateTime(LocalDateTime.now());
            
            cartMapper.updateById(existingCart);
        } else {
            // 新增购物车记录
            Cart newCart = new Cart();
            newCart.setUserId(userInfo.getId());
            newCart.setGoodsId(requestVo.getGoodsId());
            newCart.setTitle(goodsInfo.getName());
            newCart.setImages(ruleInfo.getImage());
            newCart.setOriginalPrice(ruleInfo.getOriginalPrice());
            newCart.setPrice(ruleInfo.getPrice());
            newCart.setGoodsNum(requestVo.getNum());
            newCart.setTotalAmount(BigDecimal.valueOf(requestVo.getNum()).multiply(ruleInfo.getPrice()));
            newCart.setRuleId(ruleInfo.getId());
            newCart.setRuleText(String.join(" ", requestVo.getRule()));
            newCart.setCreateTime(LocalDateTime.now());
            
            cartMapper.insert(newCart);
        }

        return calculateCartSummary(userInfo.getId());
    }

    /**
     * 处理单规格商品
     */
    private AddCartResponseVo handleSingleSpecGoods(AddCartRequestVo requestVo, UserSimpleDataVo userInfo, Goods goodsInfo) {
        if (goodsInfo.getStock() <= 0) {
            throw new BusinessException(-3, "该商品库存不足");
        }

        // 查询购物车中是否已有相同商品
        Cart existingCart = cartMapper.selectOne(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userInfo.getId())
                .eq(Cart::getGoodsId, requestVo.getGoodsId())
        );

        if (existingCart != null) {
            // 更新购物车中商品数量
            int newNum = existingCart.getGoodsNum() + requestVo.getNum();
            BigDecimal newTotalAmount = BigDecimal.valueOf(newNum).multiply(goodsInfo.getPrice());
            
            existingCart.setGoodsNum(newNum);
            existingCart.setTotalAmount(newTotalAmount);
            existingCart.setUpdateTime(LocalDateTime.now());
            
            cartMapper.updateById(existingCart);
        } else {
            // 新增购物车记录
            Cart newCart = new Cart();
            newCart.setUserId(userInfo.getId());
            newCart.setGoodsId(requestVo.getGoodsId());
            newCart.setTitle(goodsInfo.getName());
            
            // 解析商品轮播图，取第一张作为封面
            String firstImage = "";
            if (goodsInfo.getSliderImage() != null && !goodsInfo.getSliderImage().isEmpty()) {
                List<String> imageList = JSONUtil.toList(goodsInfo.getSliderImage(), String.class);
                if (!imageList.isEmpty()) {
                    firstImage = imageList.get(0);
                }
            }
            newCart.setImages(firstImage);
            
            newCart.setOriginalPrice(goodsInfo.getOriginalPrice());
            newCart.setPrice(goodsInfo.getPrice());
            newCart.setGoodsNum(requestVo.getNum());
            newCart.setTotalAmount(BigDecimal.valueOf(requestVo.getNum()).multiply(goodsInfo.getPrice()));
            newCart.setRuleId(0); // 单规格商品ruleId为0
            newCart.setCreateTime(LocalDateTime.now());
            
            cartMapper.insert(newCart);
        }

        return calculateCartSummary(userInfo.getId());
    }

    /**
     * 计算购物车汇总信息
     */
    private AddCartResponseVo calculateCartSummary(Integer userId) {
        // 查询购物车商品总数量
        List<Cart> cartList = cartMapper.selectList(
            new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId)
        );
        
        long cartNum = 0;
        BigDecimal cartAmount = BigDecimal.ZERO;
        
        for (Cart cart : cartList) {
            cartNum += cart.getGoodsNum();
            cartAmount = cartAmount.add(cart.getTotalAmount());
        }

        AddCartResponseVo responseVo = new AddCartResponseVo();
        responseVo.setCartNum(cartNum);
        responseVo.setCartAmount(cartAmount);
        
        return responseVo;
    }

    /**
     * 获取购物车列表
     * @param queryVo ComQueryVo 分页数据
     * @return 购物车列表响应参数
     */
    @Override
    public PageResult<CartListResponseVo.CartItemVo> getCartList(ComQueryVo queryVo) {

        UserSimpleDataVo userInfo = frontUserHelper.getUserInfo();
        if (userInfo == null) {
            return PageResult.iPageHandle(0L, 1L, 10L, new ArrayList<>());
        }

        // 设置分页参数
        long pageNo = queryVo.getPage();
        long pageSize = queryVo.getLimit();
        
        // 确保页码从1开始
        if (pageNo < 1) {
            pageNo = 1;
        }

        // 构建查询条件
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userInfo.getId());
        queryWrapper.orderByDesc(Cart::getId);

        // 执行分页查询
        Page<Cart> pageResult = cartMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);

        // 获取查询结果
        List<Cart> cartList = pageResult.getRecords();

        // 转换为响应VO
        List<CartListResponseVo.CartItemVo> cartItemVoList = BeanUtil.copyToList(cartList, CartListResponseVo.CartItemVo.class);

        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        for (CartListResponseVo.CartItemVo cartItemVo : cartItemVoList) {
            cartItemVo.setImages(imagesHelper.getGoodsLogoStr(cartItemVo.getImages(), storeDomain));
        }

        // 返回分页结果
        return PageResult.iPageHandle(pageResult.getTotal(), pageNo, pageSize, cartItemVoList);
    }
}
