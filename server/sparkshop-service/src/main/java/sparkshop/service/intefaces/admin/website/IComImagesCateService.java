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

import sparkshop.service.validate.admin.website.ImageCateValidate;
import sparkshop.service.vo.admin.website.ComImagesCateVo;

import java.util.List;

/**
 * 图片分类接口
 */
public interface IComImagesCateService {

    /**
     * 获取全部的商品分类
     */
    List<ComImagesCateVo> getAllImagesCate();

    /**
     * 添加分类
     * @param validate ImageCateValidate
     */
    void addImageCate(ImageCateValidate validate);

    /**
     * 编辑分类
     * @param validate ImageCateValidate
     */
    void editImageCate(ImageCateValidate validate);

    /**
     * 删除图片分类
     * @param id Integer
     */
    void delImageCate(Integer id);
}
