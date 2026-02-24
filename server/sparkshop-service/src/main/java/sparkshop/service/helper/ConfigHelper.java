// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.helper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import sparkshop.service.entity.setting.SysSetting;
import sparkshop.service.mapper.setting.SysSettingMapper;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库配置操作工具
 */
@Component
public class ConfigHelper {

    @Autowired
    private SysSettingMapper sysSettingMapper;

    @Autowired
    private HttpServletRequest request;

    @Value("${upload.resource-domain}")
    private String resourceDomain;

    /**
     * 根据类型获取配置
     * @param type 类型
     * @return Map<String, String>
     */
    public Map<String, String> get(String type) {

        List<SysSetting> configs = sysSettingMapper.selectList(
                new QueryWrapper<SysSetting>()
                        .select("id", "type", "`key`", "value")
                        .eq("type", type));

        Map<String, String> map = new LinkedHashMap<>();
        for (SysSetting config : configs) {
            map.put(config.getKey(), config.getValue());
        }

        return map;
    }

    /**
     * 设置配置的值
     * @param key 名称
     * @param val 值
     */
    public void setByKey(String key, String val) {

        if (val != null && !val.isBlank()) {
            SysSetting systemConfig = new SysSetting();
            systemConfig.setValue(val);

            sysSettingMapper.update(systemConfig, new QueryWrapper<SysSetting>()
                    .eq("`key`", key));
        }
    }

    /**
     * 批量保存配置
     * @param config Map<String, String>
     */
    public void saveConfig(Map<String, String> config) {

        config.forEach(this::setByKey);
    }

    /**
     * 获取存储引擎的map
     * @return Map<String, String>
     */
    public Map<String, String> getStoreUrlMap() {

        Map<String, String> domainMap = new LinkedHashMap<>();

        // 本地地址
        domainMap.put("local", resourceDomain + "/");

        // 阿里云地址
        Map<String, String> aliyun = this.get("store_oss");
        domainMap.put("aliyun", aliyun.get("oss_domain") + "/");

        // 腾讯云地址
        Map<String, String> qcloud = this.get("store_tencent");
        domainMap.put("qcloud", qcloud.get("tencent_domain") + "/");

        // 七牛云地址
        Map<String, String> qiniu = this.get("store_qiniu");
        domainMap.put("qiniu", qiniu.get("qiniu_domain") + "/");

        return domainMap;
    }

    /**
     * 获取当前存储引擎的地址
     * @return Map<String, String>
     */
    public Map<String, String> getNowStoreDomain() {

        Map<String, String> storeSet = this.get("store");
        Map<String, String> domainMap = new HashMap<>();

        if (storeSet.get("store_way").equals("local")) {

            domainMap.put("type", "local");
            domainMap.put("domain", resourceDomain);
        } else if (storeSet.get("store_way").equals("aliyun")) {

            domainMap.put("type", "aliyun");
            Map<String, String> aliyun = this.get("store_oss");
            domainMap.put("domain", aliyun.get("oss_domain"));
        } else if (storeSet.get("store_way").equals("qcloud")) {

            domainMap.put("type", "qcloud");
            Map<String, String> qcloud = this.get("store_tencent");
            domainMap.put("domain", qcloud.get("tencent_domain"));
        } else if (storeSet.get("store_way").equals("qiniu")) {

            domainMap.put("type", "qiniu");
            Map<String, String> qiniu = this.get("store_qiniu");
            domainMap.put("domain", qiniu.get("qiniu_domain"));
        }

        return domainMap;
    }

    /**
     * 获取支付方式
     * @return Map<String, Object> 包含支付方式映射和默认支付方式
     */
    public Map<String, Object> getPayWay() {
        // 支付方式开启情况，使用与PHP版本一致的键名
        Map<String, String> payWayMap = new HashMap<>();
        
        // 查询各个支付方式的开启状态
        List<SysSetting> paySettings = sysSettingMapper.selectList(
                new QueryWrapper<SysSetting>()
                        .select("`key`", "value", "type")
                        .in("`key`", "wechat_pay_open", "alipay_open", "balance_open"));
        
        // 构建支付方式映射，键为支付方式类型，值为开启状态
        for (SysSetting setting : paySettings) {
            payWayMap.put(setting.getType(), setting.getValue());
        }
        
        String payWay = "";
        if (payWayMap.containsKey("wechat_pay") && "1".equals(payWayMap.get("wechat_pay"))) {
            payWay = "wechat_pay";
        } else if (payWayMap.containsKey("alipay") && "1".equals(payWayMap.get("alipay"))) {
            payWay = "alipay";
        } else if (payWayMap.containsKey("balance_pay") && "1".equals(payWayMap.get("balance_pay"))) {
            payWay = "balance";
        }

        Map<String, Object> result = new HashMap<>();
        result.put("payWayMap", payWayMap);
        result.put("payWay", payWay);
        
        return result;
    }
}
