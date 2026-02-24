// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.article;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.service.entity.article.Article;
import sparkshop.service.intefaces.front.article.IFrontArticleService;
import sparkshop.service.mapper.article.ArticleMapper;

@Service
public class FrontArticleServiceImpl implements IFrontArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 获取文章详情
     * @param id int
     * @return Article
     */
    @Override
    public Article getArticleById(int id) {

        Article articleInfo = articleMapper.selectById(id);

        articleInfo.setViews(articleInfo.getViews() + 1);
        articleMapper.updateById(articleInfo);

        return articleInfo;
    }
}
