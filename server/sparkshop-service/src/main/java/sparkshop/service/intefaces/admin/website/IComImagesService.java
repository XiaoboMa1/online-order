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
import sparkshop.service.validate.admin.website.UploadValidate;
import sparkshop.service.vo.admin.website.ComImagesVo;
import sparkshop.service.vo.admin.website.ImageSearchVo;

/**
 * 图片接口
 */
public interface IComImagesService {

    /**
     * 图片列表
     * @param imageSearchVo ImageSearchVo
     * @return PageResult<ComImagesVo>
     */
    PageResult<ComImagesVo> getImageList(ImageSearchVo imageSearchVo);

    /**
     * 上传文件
     * @param validate UploadValidate
     */
    void uploadFile(UploadValidate validate);

    /**
     * 批量删除图片
     * @param ids String
     */
    void deleteImages(String ids);
}
