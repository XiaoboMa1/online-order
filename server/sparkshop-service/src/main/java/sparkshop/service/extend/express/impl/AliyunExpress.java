// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.express.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.entity.order.OrderExpress;
import sparkshop.service.extend.express.IExpress;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.mapper.order.OrderExpressMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云物流服务实现
 */
@Component
@Slf4j
public class AliyunExpress implements IExpress {

    @Autowired
    private ConfigHelper configHelper;

    @Autowired
    private OrderExpressMapper orderExpressMapper;

    /**
     * 物流查询
     * status 0:正常查询 201:快递单号错误 203:快递公司不存在 204:快递公司识别失败 205:没有信息 207:该单号被限制，错误单号
     * deliverystatus: 0：快递收件(揽件)1.在途中 2.正在派件 3.已签收 4.派送失败 5.疑难件 6.退件签收
     * @param param 查询参数
     * @return 物流信息
     */
    @Override
    public ExpressResult search(Map<String, Object> param) {
        try {
            String host = "https://wuliu.market.alicloudapi.com"; // api访问链接
            String path = "/kdi"; // API访问后缀
            Map<String, String> expressConfig = configHelper.get("express");
            String appcode = expressConfig.get("app_code"); // 开通服务后 买家中心-查看AppCode
            
            // 构建查询参数
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("no", param.get("no"));
            queryParams.put("type", param.get("type"));
            
            // 发送请求
            HttpResponse response = HttpRequest.get(host + path)
                    .form(queryParams)
                    .header("Authorization", "APPCODE " + appcode)
                    .execute();
            
            int httpCode = response.getStatus();
            String body = response.body();
            
            if (httpCode == 200) {
                JSONObject result = JSONUtil.parseObj(body);
                boolean isEnd = false;
                Integer deliveryStatus = null;
                
                if (result.getInt("status") == 0 && result.containsKey("result")) {
                    JSONObject resultData = result.getJSONObject("result");
                    if (resultData.containsKey("deliverystatus")) {
                        deliveryStatus = resultData.getInt("deliverystatus");
                        if (deliveryStatus >= 3) {
                            isEnd = true;
                        }
                    }
                }
                
                // 更新物流信息到数据库
                updateOrderExpress(param, isEnd, body);
                
                return ExpressResult.success(body, deliveryStatus, isEnd);
            } else {
                return handleHttpError(httpCode, convertHeaders(response.headers()));
            }
        } catch (Exception e) {
            log.error("查询物流信息异常: {}", e.getMessage());
            return ExpressResult.error(-8, "查询物流信息异常: " + e.getMessage());
        }
    }

    /**
     * 更新订单物流信息
     * @param param 查询参数
     * @param isEnd 是否结束
     * @param body 物流信息
     */
    private void updateOrderExpress(Map<String, Object> param, boolean isEnd, String body) {
        try {
            OrderExpress orderExpress = new OrderExpress();
            orderExpress.setId((Integer) param.get("id"));
            orderExpress.setOrderId((Integer) param.get("order_id"));
            orderExpress.setEndFlag(isEnd ? 1 : 2);
            orderExpress.setExpress(body);
            orderExpress.setUpdateTime(LocalDateTime.now());
            
            orderExpressMapper.updateById(orderExpress);
        } catch (Exception e) {
            log.error("更新物流信息失败: {}", e.getMessage());
        }
    }

    /**
     * 转换响应头
     * @param headers 原始响应头
     * @return 转换后的响应头
     */
    private Map<String, String> convertHeaders(Map<String, java.util.List<String>> headers) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                result.put(entry.getKey(), entry.getValue().get(0));
            }
        }
        return result;
    }

    /**
     * 处理HTTP错误
     * @param httpCode HTTP状态码
     * @param headers 响应头
     * @return 错误结果
     */
    private ExpressResult handleHttpError(int httpCode, Map<String, String> headers) {
        if (httpCode == 400) {
            if (headers.containsKey("Invalid Param Location")) {
                return ExpressResult.error(-1, "参数错误");
            } else if (headers.containsKey("Invalid AppCode")) {
                return ExpressResult.error(-2, "AppCode错误");
            } else if (headers.containsKey("Invalid Url")) {
                return ExpressResult.error(-3, "请求的 Method、Path 或者环境错误");
            }
        } else if (httpCode == 403) {
            if (headers.containsKey("Unauthorized")) {
                return ExpressResult.error(-4, "服务未被授权（或URL和Path不正确）");
            } else if (headers.containsKey("Quota Exhausted")) {
                return ExpressResult.error(-5, "套餐包次数用完");
            } else if (headers.containsKey("Api Market Subscription quota exhausted")) {
                return ExpressResult.error(-6, "套餐包次数用完，请续购套餐");
            }
        } else if (httpCode == 500) {
            return ExpressResult.error(-7, "API网关错误");
        } else if (httpCode == 0) {
            return ExpressResult.error(-8, "URL错误");
        }
        
        String errorMessage = headers.getOrDefault("x-ca-error-message", "参数名错误 或 其他错误");
        return ExpressResult.error(-7, errorMessage);
    }
}