// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.config;

import cn.hutool.jwt.JWT;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import sparkshop.common.constant.SparkShopConstant;

@Component
public class LoginInterceptor implements HandlerInterceptor {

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

            // 放行
            return true;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            // 设置响应状态码
            response.setStatus(403);
            // 设置响应字符集和响应内容
            response.setCharacterEncoding("UTF-8");
            String errorMessage = "登录过期";

            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write("{\"code\": 403, \"data\": \"\", \"msg\": \"" + errorMessage + "\"}");

            // 不放行
            return false;
        }
    }
}
