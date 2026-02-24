// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.common.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import sparkshop.common.core.AjaxResult;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信小程序发货信息管理工具类
 */
@Slf4j
public class WechatShippingUtil {

    private String appId;
    private String appSecret;
    private String accessToken;

    /**
     * 设置微信小程序配置
     * @param appId 小程序AppID
     * @param appSecret 小程序AppSecret
     */
    public void setConfig(String appId, String appSecret) {
        this.appId = appId;
        this.appSecret = appSecret;
    }

    /**
     * 获取微信小程序access_token
     * @return String
     */
    private String getAccessToken() {
        if (accessToken != null) {
            return accessToken;
        }

        String tokenUrl = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + appId + "&secret=" + appSecret;
        HttpResponse tokenResponse = HttpRequest.get(tokenUrl).execute();
        
        if (!tokenResponse.isOk()) {
            throw new RuntimeException("获取微信access_token失败");
        }
        
        JSONObject tokenResult = JSONUtil.parseObj(tokenResponse.body());
        
        if (tokenResult.containsKey("errcode")) {
            throw new RuntimeException("获取微信access_token失败: " + tokenResult.getStr("errmsg"));
        }
        
        accessToken = tokenResult.getStr("access_token");
        if (StringUtils.isEmpty(accessToken)) {
            throw new RuntimeException("获取微信access_token失败: access_token为空");
        }
        
        return accessToken;
    }

    /**
     * 查询小程序是否已完成交易结算管理确认
     * [调用该接口可查询小程序账号是否已完成交易结算管理确认（即对小程序已关联的所有商户号都完成了订单管理授权或解绑）。已完成订单管理授权的商户号，产生的订单均需要通过发货信息管理服务进行发货。]
     * @return AjaxResult
     */
    public AjaxResult<Object> confirmationCompleted() {
        try {
            String url = "https://api.weixin.qq.com/wxa/sec/order/is_trade_management_confirmation_completed?access_token=" + getAccessToken();
            
            Map<String, Object> params = new HashMap<>();
            params.put("appid", appId);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            
            if (result.getInt("errcode") == 0) {
                Map<String, Object> data = new HashMap<>();
                data.put("completed", result.getBool("completed"));
                return AjaxResult.success("success", data);
            }
            
            return AjaxResult.failed(-2, result.getStr("errmsg"));
        } catch (Exception e) {
            log.error("查询交易结算管理确认状态失败", e);
            return AjaxResult.failed(-2, "查询交易结算管理确认状态失败: " + e.getMessage());
        }
    }

    /**
     * 查询小程序是否已开通发货信息管理服务
     * @return AjaxResult
     */
    public AjaxResult<Object> tradeManaged() {
        try {
            String url = "https://api.weixin.qq.com/wxa/sec/order/is_trade_managed?access_token=" + getAccessToken();
            
            Map<String, Object> params = new HashMap<>();
            params.put("appid", appId);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            
            if (result.getInt("errcode") == 0) {
                Map<String, Object> data = new HashMap<>();
                data.put("is_trade_managed", result.getBool("is_trade_managed"));
                return AjaxResult.success("success", data);
            }
            
            return AjaxResult.failed(-2, result.getStr("errmsg"));
        } catch (Exception e) {
            log.error("查询发货信息管理服务开通状态失败", e);
            return AjaxResult.failed(-2, "查询发货信息管理服务开通状态失败: " + e.getMessage());
        }
    }

    /**
     * 发货信息录入接口
     * @param merchantId 商户ID
     * @param orderNo 订单号
     * @param logisticsType 物流类型 1、实体物流配送采用快递公司进行实体物流配送形式 2、同城配送 3、虚拟商品，虚拟商品，例如话费充值，点卡等，无实体配送形式 4、用户自提
     * @param openId 用户openid
     * @param shipping 发货信息
     * @return AjaxResult
     */
    public AjaxResult<Object> uploadShipping(String merchantId, String orderNo, Integer logisticsType, String openId, Map<String, Object> shipping) {

        try {

            String url = "https://api.weixin.qq.com/wxa/sec/order/upload_shipping_info?access_token=" + getAccessToken();
            Map<String, Object> params = new HashMap<>();
            
            // 订单关键信息
            Map<String, Object> orderKey = new HashMap<>();
            orderKey.put("order_number_type", 1);
            orderKey.put("mchid", merchantId);
            orderKey.put("out_trade_no", orderNo);
            params.put("order_key", orderKey);
            
            // 物流信息
            params.put("logistics_type", logisticsType);
            params.put("delivery_mode", "UNIFIED_DELIVERY");
            params.put("is_all_delivered", true);
            params.put("upload_time", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
            
            // 支付者信息
            Map<String, Object> payer = new HashMap<>();
            payer.put("openid", openId);
            params.put("payer", payer);
            
            // 获取快递公司映射
            Map<String, String> expressMap = getDeliveryList();
            
            // 发货列表
            Map<String, Object> shippingParam = new HashMap<>();
            shippingParam.put("tracking_no", shipping.getOrDefault("tracking_no", ""));
            shippingParam.put("express_company", expressMap.getOrDefault(shipping.get("express_company"), ""));
            shippingParam.put("item_desc", shipping.get("item_desc"));
            shippingParam.put("contact", handleContact((Map<String, Object>) shipping.get("contact")));
            
            // 自提去掉物流
            if (logisticsType == 4) {
                shippingParam.remove("tracking_no");
                shippingParam.remove("express_company");
            }
            
            params.put("shipping_list", new Object[]{shippingParam});
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            return AjaxResult.success("success", result);
        } catch (Exception e) {
            log.error("发货信息录入失败", e);
            return AjaxResult.failed(-2, "发货信息录入失败: " + e.getMessage());
        }
    }

    /**
     * 消息跳转路径设置接口
     * @param path 跳转路径
     * @return AjaxResult
     */
    public AjaxResult<Object> setMsgJumpPath(String path) {
        try {
            String url = "https://api.weixin.qq.com/wxa/sec/order/set_msg_jump_path?access_token=" + getAccessToken();
            
            Map<String, Object> params = new HashMap<>();
            params.put("path", path);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            return AjaxResult.success("success", result);
        } catch (Exception e) {
            log.error("消息跳转路径设置失败", e);
            return AjaxResult.failed(-2, "消息跳转路径设置失败: " + e.getMessage());
        }
    }

    /**
     * 确认收货提醒接口
     * @param receivedTime 收货时间
     * @param transactionId 微信支付订单号
     * @return AjaxResult
     */
    public AjaxResult<Object> notifyConfirmReceive(String receivedTime, String transactionId) {
        try {
            String url = "https://api.weixin.qq.com/wxa/sec/order/notify_confirm_receive?access_token=" + getAccessToken();
            
            Map<String, Object> params = new HashMap<>();
            params.put("transaction_id", transactionId);
            params.put("received_time", receivedTime);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            return AjaxResult.success("success", result);
        } catch (Exception e) {
            log.error("确认收货提醒失败", e);
            return AjaxResult.failed(-2, "确认收货提醒失败: " + e.getMessage());
        }
    }

    /**
     * 获取运力id列表
     * 提醒: 本处是拿腾讯的快递编码 与本系统用的快递编码做转换
     * @return Map<String, String>
     */
    public Map<String, String> getDeliveryList() {
        // 系统码 => 腾讯码
        Map<String, String> expressMap = new LinkedHashMap<>();
        expressMap.put("SFEXPRESS", "SF");
        expressMap.put("YTO", "YTO");
        expressMap.put("YUNDA", "YD");
        expressMap.put("STO", "STO");
        expressMap.put("ZTO", "ZTO");
        expressMap.put("JITU", "JTSD");
        expressMap.put("CHINAPOST", "YZPY");
        expressMap.put("EMS", "YZPY");
        expressMap.put("JD", "JDKY");
        expressMap.put("HTKY", "HTKY");
        expressMap.put("YUNDA56", "YDKY");
        expressMap.put("ZJS", "ZJS");
        expressMap.put("TTKDEX", "TTKDEX");
        
        return expressMap;
    }

    /**
     * 获取收货状态 订单状态枚举：(1) 待发货；(2) 已发货；(3) 确认收货；(4) 交易完成；(5) 已退款。
     * @param orderNo 订单号
     * @return AjaxResult
     */
    public AjaxResult<Object> getOrderInfo(String orderNo) {
        try {
            String url = "https://api.weixin.qq.com/wxa/sec/order/get_order?access_token=" + getAccessToken();
            
            Map<String, Object> params = new HashMap<>();
            params.put("merchant_trade_no", orderNo);
            
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(params))
                    .execute();
            
            JSONObject result = JSONUtil.parseObj(response.body());
            
            if (result.getInt("errcode") == 0) {
                JSONObject order = result.getJSONObject("order");
                Map<String, Object> data = new HashMap<>();
                data.put("order_state", order.getInt("order_state"));
                return AjaxResult.success("success", data);
            }
            
            return AjaxResult.failed(-2, result.getStr("errmsg"));
        } catch (Exception e) {
            log.error("获取订单信息失败", e);
            return AjaxResult.failed(-2, "获取订单信息失败: " + e.getMessage());
        }
    }

    /**
     * 处理联系人
     * @param contact 联系人信息
     * @return Map<String, Object>
     */
    private Map<String, Object> handleContact(Map<String, Object> contact) {
        if (contact != null) {
            String consignorContact = (String) contact.get("consignor_contact");
            if (StringUtils.isNotEmpty(consignorContact)) {
                contact.put("consignor_contact", encryptTel(consignorContact));
            }
            
            String receiverContact = (String) contact.get("receiver_contact");
            if (StringUtils.isNotEmpty(receiverContact)) {
                contact.put("receiver_contact", encryptTel(receiverContact));
            }
        }
        return contact;
    }

    /**
     * 加密电话号码
     * @param tel 电话号码
     * @return String
     */
    private String encryptTel(String tel) {
        if (StringUtils.isEmpty(tel) || tel.length() < 7) {
            return tel;
        }
        return tel.substring(0, 3) + "****" + tel.substring(tel.length() - 4);
    }
}