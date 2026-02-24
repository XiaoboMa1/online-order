// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.sms.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.extend.sms.ISms;
import sparkshop.service.helper.ConfigHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云短信服务实现
 */
@Component
@Slf4j
public class AliyunSms implements ISms {

    @Autowired
    private ConfigHelper configHelper;

    private Client client;

    /**
     * 初始化阿里云短信客户端
     */
    private void initClient() {
        try {
            Map<String, String> smsConfig = configHelper.get("sms");
            String accessKeyId = smsConfig.get("access_key_id");
            String accessKeySecret = smsConfig.get("access_key_secret");
            
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret);
            // 访问的域名
            config.endpoint = "dysmsapi.aliyuncs.com";
            client = new Client(config);
        } catch (Exception e) {
            log.error("初始化阿里云短信客户端失败: {}", e.getMessage());
            throw new RuntimeException("初始化阿里云短信客户端失败", e);
        }
    }

    /**
     * 发送短信
     * @param phoneNumbers 手机号码
     * @param templateCode 模板CODE
     * @param templateParam 模板参数
     * @return 发送结果
     */
    @Override
    public boolean sendSms(String phoneNumbers, String templateCode, Map<String, String> templateParam) {
        try {
            if (client == null) {
                initClient();
            }

            Map<String, String> smsConfig = configHelper.get("sms");
            String signName = smsConfig.get("sign_name");

            // 构建模板参数JSON字符串
            /**
             * Map<String, String> templateParam = new HashMap<>();
             * templateParam.put("code", "123456");
             */
            String templateParamJson = buildTemplateParamJson(templateParam);

            SendSmsRequest sendSmsRequest = new SendSmsRequest()
                    .setPhoneNumbers(phoneNumbers)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam(templateParamJson);

            SendSmsResponse response = client.sendSms(sendSmsRequest);
            
            if ("OK".equals(response.getBody().getCode())) {
                log.info("短信发送成功, 手机号: {}, 模板CODE: {}, 发送ID: {}", 
                        phoneNumbers, templateCode, response.getBody().getBizId());
                return true;
            } else {
                log.error("短信发送失败, 手机号: {}, 模板CODE: {}, 错误码: {}, 错误信息: {}", 
                        phoneNumbers, templateCode, response.getBody().getCode(), response.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("发送短信异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 构建模板参数JSON字符串
     * @param templateParam 模板参数Map
     * @return JSON字符串
     */
    private String buildTemplateParamJson(Map<String, String> templateParam) {
        if (templateParam == null || templateParam.isEmpty()) {
            return "{}";
        }

        StringBuilder jsonBuilder = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : templateParam.entrySet()) {
            if (!first) {
                jsonBuilder.append(",");
            }
            jsonBuilder.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
            first = false;
        }
        jsonBuilder.append("}");
        
        return jsonBuilder.toString();
    }
}