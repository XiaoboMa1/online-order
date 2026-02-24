// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import cn.hutool.http.ContentType;
import cn.hutool.json.JSONUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.service.intefaces.front.order.INotifyService;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("api/notify")
@Tag(name = "首页接口")
public class NotifyController {

    @Autowired
    private INotifyService notifyService;

    @RequestMapping("/wechat")
    @Operation(summary = "微信支付回调")
    @ResponseBody
    public void wechat(HttpServletRequest request, HttpServletResponse response) throws Exception {

        notifyService.wechatNotify(request);

        Map<String, String> map = new HashMap<>(12);
        response.setStatus(200);
        map.put("code", "SUCCESS");
        map.put("message", "SUCCESS");

        response.setHeader("Content-type", ContentType.JSON.toString());
        response.getOutputStream().write(JSONUtil.toJsonStr(map).getBytes(StandardCharsets.UTF_8));
        response.flushBuffer();
    }

    @RequestMapping("/alipay")
    @Operation(summary = "支付宝支付回调")
    @ResponseBody
    public String alipay(HttpServletRequest request) {

        return notifyService.alipayNotify(request);
    }
}
