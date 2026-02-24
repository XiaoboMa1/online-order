// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.website;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.website.ArticleValidate;
import sparkshop.service.vo.admin.website.ArticleQueryVo;
import sparkshop.service.vo.admin.website.ArticleVo;

public interface IArticleService {

    /**
     * 获取文章列表
     * @param queryVo ArticleQueryVo
     * @return PageResult<ArticleVo>
     */
    PageResult<ArticleVo> getArticleList(ArticleQueryVo queryVo);

    /**
     * 添加文章
     * @param validate ArticleValidate
     */
    void addArticle(ArticleValidate validate);

    /**
     * 编辑文章
     * @param validate ArticleValidate
     */
    void editArticle(ArticleValidate validate);

    /**
     * 获取文章内容
     * @param id Integer
     * @return ArticleVo
     */
    ArticleVo getArticleById(Integer id);

    /**
     * 删除文章
     * @param id Integer
     */
    void delArticle(Integer id);
}
