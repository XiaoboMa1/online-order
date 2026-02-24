// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.diy;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.service.entity.article.Article;
import sparkshop.service.entity.goods.Goods;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.diy.IDiyService;
import sparkshop.service.mapper.article.ArticleMapper;
import sparkshop.service.mapper.goods.GoodsMapper;
import sparkshop.service.vo.admin.diy.DiyArticleVo;
import sparkshop.service.vo.admin.diy.DiyGoodsQueryVo;
import sparkshop.service.vo.admin.diy.DiyGoodsVo;
import sparkshop.service.vo.admin.diy.DiySaveVo;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.admin.website.ArticleQueryVo;

import java.sql.Wrapper;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class DiyServiceImpl implements IDiyService {

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public Map<String, String> getDiyInfo() {

        Map<String, String> map = configHelper.get("diy");

        // domain
        Map<String, String> domain = configHelper.getStoreUrlMap();
        map.put("domain", JSONUtil.toJsonStr(domain));

        return map;
    }

    /**
     * 获取商品列表
     * @return List<DiyGoodsVo>
     */
    @Override
    public List<DiyGoodsVo> getGoodsList(DiyGoodsQueryVo queryVo) {

        QueryWrapper<Goods> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id,slider_image,name,price,original_price");
        queryWrapper.eq("is_del", 2);
        queryWrapper.eq("is_show", 1);

        if (queryVo.getCateId() != null && queryVo.getCateId() > 0) {
            queryWrapper.eq("cate_id", queryVo.getCateId());
        }

        if (queryVo.getSortType().equals("price")) {
            queryWrapper.orderByDesc("price");
        } else if (queryVo.getSortType().equals("sales")) {
            queryWrapper.orderByDesc("sales");
        } else {
            queryWrapper.orderByDesc("id");
        }
        queryWrapper.last("limit " + queryVo.getNum());

        List<Goods> goodsList = goodsMapper.selectList(queryWrapper);
        Map<String, String> storeDomain = configHelper.getStoreUrlMap();
        List<DiyGoodsVo> goodsVoList = new LinkedList<>();

        for (Goods goods : goodsList) {
            DiyGoodsVo goodsVo = new DiyGoodsVo();
            BeanUtils.copyProperties(goods, goodsVo);

            goodsVo.setSliderImage(imagesHelper.getGoodsLogo(JSONUtil.toList(goods.getSliderImage(), GoodsImageItemVo.class), storeDomain));

            goodsVoList.add(goodsVo);
        }

        return goodsVoList;
    }

    /**
     * 获取文章列表
     * @param queryVo ArticleQueryVo
     * @return List<DiyArticleVo>
     */
    @Override
    public List<DiyArticleVo> getArticleList(ArticleQueryVo queryVo) {

       QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
       if (queryVo.getCateId() != null && queryVo.getCateId() > 0) {
           queryWrapper.eq("cate_id", queryVo.getCateId());
       }
       queryWrapper.orderByDesc("id").last("limit " + queryVo.getLimit());

       List<Article> articleList = articleMapper.selectList(queryWrapper);

        return BeanUtil.copyToList(articleList, DiyArticleVo.class);
    }

    /**
     * 保存diy配置
     * @param diySaveVo DiySaveVo
     */
    @Override
    public void saveDiy(DiySaveVo diySaveVo) {

        configHelper.setByKey("miniapp_home_diy", diySaveVo.getData());
        configHelper.setByKey("miniapp_home_bg_diy", diySaveVo.getBg());
    }
}