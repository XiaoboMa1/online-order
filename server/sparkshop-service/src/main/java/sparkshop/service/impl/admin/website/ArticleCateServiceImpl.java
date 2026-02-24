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

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.core.PageResult;
import sparkshop.common.exception.BusinessException;
import sparkshop.common.utils.StringUtils;
import sparkshop.common.utils.ToolUtils;
import sparkshop.service.entity.article.Article;
import sparkshop.service.entity.article.ArticleCate;
import sparkshop.service.intefaces.admin.website.IArticleCateService;
import sparkshop.service.mapper.article.ArticleCateMapper;
import sparkshop.service.mapper.article.ArticleMapper;
import sparkshop.service.validate.admin.website.ArticleCateValidate;
import sparkshop.service.vo.admin.website.ArticleCateVo;
import sparkshop.service.vo.common.ComQueryVo;

import java.util.LinkedList;
import java.util.List;

@Service
public class ArticleCateServiceImpl implements IArticleCateService {

    @Autowired
    ArticleCateMapper articleCateMapper;

    @Autowired
    ArticleMapper articleMapper;

    /**
     * 获取文章分类列表
     * @param queryVo ComQueryVo
     * @return PageResult<ArticleCateVo>
     */
    @Override
    public PageResult<ArticleCateVo> getArticleCateList(ComQueryVo queryVo) {

        long pageNo   = queryVo.getPage();
        long pageSize = queryVo.getLimit();

        // 查出数据库原始数据
        QueryWrapper<ArticleCate> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(queryVo.getName())) {
            queryWrapper.like("name", queryVo.getName());
        }

        queryWrapper.orderByDesc("id");
        Page<ArticleCate> articleCateRes = articleCateMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
        // 转可输出vo
        List<ArticleCateVo> articleCateList = BeanUtil.copyToList(articleCateRes.getRecords(), ArticleCateVo.class);

        // 包装成分页
        return PageResult.iPageHandle(articleCateRes.getTotal(), pageNo, pageSize, articleCateList);
    }

    /**
     * 添加文章分类
     * @param validate ArticleCateValidate
     */
    @Override
    public void addArticleCate(ArticleCateValidate validate) {

        ArticleCate articleCateInfo = articleCateMapper.selectOne(Wrappers.<ArticleCate>lambdaQuery()
                .eq(ArticleCate::getName, validate.getName()).last("limit 1"));
        if (articleCateInfo != null) {
            throw new BusinessException("该文章分类已经存在");
        }

        ArticleCate articleCate = new ArticleCate();
        BeanUtils.copyProperties(validate, articleCate);
        articleCate.setCreateTime(ToolUtils.nowDateTime());

        articleCateMapper.insert(articleCate);
    }

    /**
     * 编辑文章分类
     * @param validate ArticleCateValidate
     */
    @Override
    public void editArticleCate(ArticleCateValidate validate) {

        ArticleCate articleCateInfo = articleCateMapper.selectOne(Wrappers.<ArticleCate>lambdaQuery()
                .eq(ArticleCate::getName, validate.getName()).ne(ArticleCate::getId, validate.getId()).last("limit 1"));
        if (articleCateInfo != null) {
            throw new BusinessException("该文章分类已经存在");
        }

        ArticleCate info = articleCateMapper.selectOne(Wrappers.<ArticleCate>lambdaQuery()
                .eq(ArticleCate::getName, validate.getName()).last("limit 1"));
        BeanUtils.copyProperties(validate, info);
        info.setUpdateTime(ToolUtils.nowDateTime());

        articleCateMapper.updateById(info);
    }

    /**
     * 删除文章分类
     * @param id Integer
     */
    @Override
    public void delArticleCate(Integer id) {

        Article articleInfo = articleMapper.selectOne(Wrappers.<Article>lambdaQuery().eq(Article::getCateId, id).last("limit 1"));
        if (articleInfo != null) {
            throw new BusinessException("该分类已被使用无法删除");
        }

        articleCateMapper.deleteById(id);
    }
}
