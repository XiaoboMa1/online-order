// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.common;

import org.springframework.web.multipart.MultipartFile;
import sparkshop.service.vo.common.ComUploadVo;
import sparkshop.service.vo.common.SmsRequestVo;

public interface ICommonService {

    /**
     * 图片上传
     * @param file MultipartFile
     * @return ComUploadVo
     */
    ComUploadVo upload(MultipartFile file);

    /**
     * 发送短信验证码
     * @param smsRequest 短信请求参数
     */
    void sendSmsCode(SmsRequestVo smsRequest);
}
