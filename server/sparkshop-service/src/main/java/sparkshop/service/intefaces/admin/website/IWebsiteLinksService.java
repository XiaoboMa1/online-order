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
import sparkshop.service.validate.admin.website.WebsiteValidate;
import sparkshop.service.vo.admin.website.WebsiteLinksVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IWebsiteLinksService {

    /**
     * 获取友情链接地址
     * @param queryVo ComQueryVo
     * @return PageResult<WebsiteVo>
     */
    PageResult<WebsiteLinksVo> getWebsiteLinksList(ComQueryVo queryVo);

    /**
     * 添加友情链接
     * @param validate WebsiteValidate
     */
    void addWebsiteLinks(WebsiteValidate validate);

    /**
     * 编辑友情链接
     * @param validate WebsiteValidate
     */
    void editWebsiteLinks(WebsiteValidate validate);

    /**
     * 删除友链
     * @param id Integer
     */
    void delWebsiteLinks(Integer id);
}
