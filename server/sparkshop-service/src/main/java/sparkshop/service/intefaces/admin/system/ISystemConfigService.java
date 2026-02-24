// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.system;

import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.vo.admin.system.BaseConfigVo;
import sparkshop.service.vo.admin.system.PayConfigVo;
import sparkshop.service.vo.admin.system.StoreConfigVo;

import java.util.Map;

public interface ISystemConfigService {

    /**
     * 获取基础配置
     * @return BaseConfigVo
     */
    BaseConfigVo getSystemConfig();

    /**
     * 支付配置
     * @return PayConfigVo
     */
    PayConfigVo getPayConfig();

    /**
     * 获取存储配置
     * @return StoreConfigVo
     */
    StoreConfigVo getStoreConfig();

    /**
     * 上传文件
     * @param file MultipartFile
     * @return String
     */
    Map<String, String> uploadFile(MultipartFile file);
}