// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.common;

import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.extend.sms.ISms;
import sparkshop.service.extend.sms.SmsProvider;
import sparkshop.service.extend.store.IStore;
import sparkshop.service.extend.store.StoreProvider;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.front.common.ICommonService;
import sparkshop.service.vo.common.ComUploadVo;
import sparkshop.service.vo.common.SmsRequestVo;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CommonServiceImpl implements ICommonService {

    @Autowired
    StoreProvider storeProvider;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SmsProvider smsProvider;

    /**
     * 上传图片
     * @param file MultipartFile
     * @return ComUploadVo
     */
    @Override
    public ComUploadVo upload(MultipartFile file) {

        Map<String, String> storeDomain = configHelper.getNowStoreDomain();
        IStore storeEngine = storeProvider.getStore(storeDomain.get("type"));
        storeEngine.setUploadPath(uploadPath + "images/");
        String path = storeEngine.upload(file);

        ComUploadVo comUploadVo = new ComUploadVo();
        comUploadVo.setName(file.getOriginalFilename());
        comUploadVo.setPath(path);
        comUploadVo.setStore(storeDomain.get("type"));
        comUploadVo.setDomain(storeDomain.get("domain"));

        return comUploadVo;
    }

    /**
     * 发送短信验证码
     * @param smsRequest 短信请求参数
     */
    @Override
    public void sendSmsCode(SmsRequestVo smsRequest) {
        try {
            // 生成6位随机验证码
            String code = RandomUtil.randomNumbers(6);
            
            // 获取短信配置
            Map<String, String> smsConfig = configHelper.get("sms");
            String templateCode = smsConfig.get(smsRequest.getType());
            
            if (templateCode == null || templateCode.isEmpty()) {
                log.error("短信模板配置不存在，类型: {}", smsRequest.getType());
                throw new BusinessException("短信模板配置不存在");
            }
            
            // 构建模板参数
            Map<String, String> templateParam = new HashMap<>();
            templateParam.put("code", code);
            
            // 获取短信服务提供商
            ISms smsService = smsProvider.getSms("aliyun");
            
            // 发送短信
            boolean sendResult = smsService.sendSms(smsRequest.getPhone(), templateCode, templateParam);
            
            if (sendResult) {
                // 将验证码存储到Redis，有效期5分钟
                String redisKey = "sms_code:" + smsRequest.getType() + ":" + smsRequest.getPhone();
                redisTemplate.opsForValue().set(redisKey, code, 5, TimeUnit.MINUTES);
                log.info("短信验证码发送成功，手机号: {}, 类型: {}, 验证码: {}", smsRequest.getPhone(), smsRequest.getType(), code);
            } else {
                throw new BusinessException("发送短信验证码失败");
            }
        } catch (Exception e) {
            log.error("发送短信验证码失败: {}", e.getMessage(), e);
            throw new BusinessException("发送短信验证码失败");
        }
    }
}
