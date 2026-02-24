// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.impl.front.order;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alipay.api.internal.util.AlipaySignature;
import com.ijpay.alipay.AliPayApi;
import com.ijpay.core.kit.AesUtil;
import com.ijpay.core.kit.HttpKit;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sparkshop.service.extend.notify.NotifyProvider;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.intefaces.front.order.INotifyService;

import java.util.Map;

@Slf4j
@Service
public class NotifyServiceImpl implements INotifyService {

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private NotifyProvider notifyProvider;

    @Value("${upload.upload-path}/")
    private String uploadPath;

    /**
     * 微信支付回调
     * @param request HttpServletRequest
     */
    @Override
    public void wechatNotify(HttpServletRequest request) throws Exception {

        Map<String, String> wechatConfig = configHelper.get("wechat_pay");
        String result = HttpKit.readData(request);

        try {
            // 使用秘钥方式解密
            String apiV3Key = wechatConfig.get("wechat_pay_key");
            
            // 解密回调数据
            JSONObject jsonObject = JSONUtil.parseObj(result);
            JSONObject resource = jsonObject.getJSONObject("resource");
            
            String associatedData = resource.getStr("associated_data");
            String cipherText = resource.getStr("ciphertext");
            String nonceStr = resource.getStr("nonce");
            
            // 使用APIv3密钥解密
            AesUtil aesUtil = new AesUtil(apiV3Key.getBytes());
            String plainText = aesUtil.decryptToString(
                associatedData.getBytes(),
                nonceStr.getBytes(),
                cipherText
            );

            // 根据业务编码获取策略并处理订单
            JSONObject notifyData = JSONUtil.parseObj(plainText);
            notifyProvider.getStrategy(notifyData.getStr("out_trade_no")).dealOrder(notifyData, 1);
        } catch (Exception e) {
            log.error("验证支付通知失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 支付宝支付回调
     * @param request HttpServletRequest
     */
    @Override
    public String alipayNotify(HttpServletRequest request) {

        try {

            // 支付回调参数
            Map<String, String> params = AliPayApi.toMap(request);
            log.info("回调入参, {}", params);
            Map<String, String> alipayConfig = configHelper.get("alipay");

            boolean verifyResult = AlipaySignature.rsaCheckV1(params, alipayConfig.get("alipay_public_key"), "UTF-8", "RSA2");
            log.info("验证出来的结果, {}", verifyResult);
            if (!verifyResult) {
                throw new Exception("支付验签不通过");
            }

            // 根据业务编码获取策略并处理订单
            JSONObject notifyData = JSONUtil.parseObj(params);
            notifyProvider.getStrategy(params.get("out_trade_no")).dealOrder(notifyData, 2);
        } catch (Exception e) {
            log.error("支付宝回调出错，{}", e.getMessage());
            return "failure";
        }

        return "success";
    }
}
