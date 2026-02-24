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
import sparkshop.service.validate.admin.website.WebSliderValidate;
import sparkshop.service.vo.admin.website.WebsiteSliderVo;
import sparkshop.service.vo.common.ComQueryVo;

public interface IWebsiteSliderService {

    /**
     * 获取幻灯列表
     * @return PageResult<WebsiteSliderVo>
     */
    PageResult<WebsiteSliderVo> getSliderList(ComQueryVo queryVo);

    /**
     * 添加幻灯
     * @param validate WebSliderValidate
     */
    void addWebsiteSlider(WebSliderValidate validate);

    /**
     * 编辑幻灯
     * @param validate WebSliderValidate
     */
    void editWebsiteSlider(WebSliderValidate validate);

    /**
     * 删除幻灯
     * @param id Integer
     */
    void delWebsiteSlider(Integer id);
}
