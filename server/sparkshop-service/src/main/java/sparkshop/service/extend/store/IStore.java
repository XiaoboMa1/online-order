// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.store;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IStore {

    /**
     * 上传文件到存储系统
     * @param file MultipartFile
     */
    String upload(MultipartFile file);

    /**
     * 上传文件目录
     * @param uploadPath String
     */
    void setUploadPath(String uploadPath);

    /**
     * 删除图片
     * @param paths List<String>
     */
    void deleteImage(List<String> paths);
}
