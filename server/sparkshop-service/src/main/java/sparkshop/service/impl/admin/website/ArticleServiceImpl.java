// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.admin.website;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.article.Article;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.helper.ImagesHelper;
import sparkshop.service.intefaces.admin.website.IArticleService;
import sparkshop.service.mapper.article.ArticleCateMapper;
import sparkshop.service.mapper.article.ArticleMapper;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;
import sparkshop.service.validate.admin.website.ArticleValidate;
import sparkshop.service.vo.admin.goods.GoodsImageItemVo;
import sparkshop.service.vo.admin.website.ArticleQueryVo;
import sparkshop.service.vo.admin.website.ArticleVo;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class ArticleServiceImpl implements IArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleCateMapper articleCateMapper;

    @Autowired
    private ImagesHelper imagesHelper;

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 获取文章列表
     * @param queryVo ArticleQueryVo
     * @return PageResult<ArticleVo>
     */
    @Override
    public PageResult<ArticleVo> getArticleList(ArticleQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getTitle())) {
            queryWrapper.like("title", queryVo.getTitle());
        }

        if (queryVo.getCateId() != null && queryVo.getCateId() > 0) {
            queryWrapper.eq("cate_id", queryVo.getCateId());
        }
        queryWrapper.orderByDesc("create_time");

        Page<Article> articleRes = articleMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        List<ArticleVo> articleList = new LinkedList<>();
        for (Article vo : articleRes.getRecords()) {
            ArticleVo article = new ArticleVo();
            BeanUtils.copyProperties(vo, article);
            // 分类信息
            article.setCateInfo(articleCateMapper.selectById(vo.getCateId()));

            articleList.add(article);
        }

        return PageResult.iPageHandle(articleRes.getTotal(), pageNo, pageSize, articleList);
    }

    /**
     * 添加文章
     * @param validate ArticleValidate
     */
    @Override
    public void addArticle(ArticleValidate validate) {

        Article articleInfo = articleMapper.selectOne(new QueryWrapper<Article>().eq("title", validate.getTitle()));
        if (articleInfo != null) {
            throw new BusinessException("该文章已经存在");
        }

        Article article = new Article();
        BeanUtils.copyProperties(validate, article);

        if (validate.getImg() != null) {
            article.setImg(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getImg())));
        }

        article.setCreateTime(ToolUtils.nowDateTime());

        articleMapper.insert(article);
    }

    /**
     * 编辑文章
     * @param validate ArticleValidate
     */
    @Override
    public void editArticle(ArticleValidate validate) {

        Article articleInfo = articleMapper.selectOne(new QueryWrapper<Article>()
                .eq("title", validate.getTitle())
                .ne("id", validate.getId()));
        if (articleInfo != null) {
            throw new BusinessException("该文章已经存在");
        }

        Article article = articleMapper.selectById(validate.getId());
        BeanUtils.copyProperties(validate, article);

        if (validate.getImg() != null) {
            article.setImg(JSONUtil.toJsonStr(imagesHelper.getSimpleImageOne(validate.getImg())));
        }

        article.setUpdateTime(ToolUtils.nowDateTime());

        articleMapper.updateById(article);
    }

    @Override
    public ArticleVo getArticleById(Integer id) {

        Article article = articleMapper.selectById(id);
        ArticleVo articleVo = new ArticleVo();
        BeanUtils.copyProperties(article, articleVo);

        articleVo.setImg(imagesHelper.getFullImageOneStr(articleVo.getImg(), configHelper.getStoreUrlMap()));

        return articleVo;
    }

    /**
     * 删除文章
     * @param id Integer
     */
    @Override
    public void delArticle(Integer id) {

        articleMapper.deleteById(id);
    }
}
