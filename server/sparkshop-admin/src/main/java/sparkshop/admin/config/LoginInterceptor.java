// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.config;

import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONUtil;
import cn.hutool.jwt.JWT;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import sparkshop.common.constant.SparkShopConstant;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 创建登录身份校验拦截器
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 令牌验证
        String token = request.getHeader("Authorization");
        try {

            token = token.replace("Bearer ", "");
            boolean validate = JWT.of(token).setKey(SparkShopConstant.CommonData.passwordSalt.getBytes()).validate(0);
            if (!validate) {
               throw new Exception();
            }

            // 权限阻拦
            String uri = request.getRequestURI();
            JWT jwt = JWT.of(token);
            int adminId = Convert.toInt(jwt.getPayload("adminId"));
            int roleId = Convert.toInt(jwt.getPayload("roleId"));
            
            // 非超级管理员校验权限
            if (roleId != 1) {
                // 从Redis获取用户权限数据
                String authJson = (String) redisTemplate.opsForValue().get("auth:user:" + adminId);
                if (authJson == null) {
                    throw new Exception("权限数据已过期，请重新登录");
                }
                
                // 将JSON字符串转换为Map
                Map<String, Object> authMap = JSONUtil.parseObj(authJson);
                // 校验uri是否在权限列表中
                if (!authMap.containsKey(uri)) {
                    // 设置响应状态码
                    response.setStatus(403);
                    // 设置响应字符集和响应内容
                    response.setCharacterEncoding("UTF-8");
                    String errorMessage = "无权限访问此接口";

                    response.setContentType("application/json; charset=UTF-8");
                    response.getWriter().write("{\"code\": 403, \"data\": \"\", \"msg\": \"" + errorMessage + "\"}");

                    // 不放行
                    return false;
                }
            }

            // 放行
            return true;

        } catch (Exception e) {
            // 设置响应状态码
            response.setStatus(401);
            // 设置响应字符集和响应内容
            response.setCharacterEncoding("UTF-8");
            String errorMessage = "登录过期";

            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write("{\"code\": 401, \"data\": \"\", \"msg\": \"" + errorMessage + "\"}");

            // 不放行
            return false;
        }
    }
}
