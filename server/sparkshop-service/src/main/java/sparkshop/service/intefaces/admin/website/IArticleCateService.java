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
import sparkshop.service.validate.admin.website.ArticleCateValidate;
import sparkshop.service.vo.admin.website.ArticleCateVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IArticleCateService {

    /**
     * 获取文章分类列表
     * @param queryVo ComQueryVo
     * @return PageResult<ArticleCateVo>
     */
    PageResult<ArticleCateVo> getArticleCateList(ComQueryVo queryVo);

    /**
     * 添加文章分类
     * @param validate ArticleCateValidate
     */
    void addArticleCate(ArticleCateValidate validate);

    /**
     * 编辑文章分类
     * @param validate ArticleCateValidate
     */
    void editArticleCate(ArticleCateValidate validate);

    /**
     * 删除文章分类
     * @param id Integer
     */
    void delArticleCate(Integer id);
}