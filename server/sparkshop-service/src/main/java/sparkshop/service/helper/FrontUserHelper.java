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

import cn.hutool.core.convert.Convert;
import cn.hutool.jwt.JWT;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import sparkshop.common.constant.SparkShopConstant;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

@Component
public class FrontUserHelper {

    /**
     * 获取登录用户信息
     * @return UserSimpleDataVo
     */
    public UserSimpleDataVo getUserInfo() {

        HttpServletRequest request = getCurrentRequest();
        String token = request.getHeader("Authorization");
        UserSimpleDataVo localUser = new UserSimpleDataVo();

        try {

            token = token.replace("Bearer ", "");
            boolean validate = JWT.of(token).setKey(SparkShopConstant.CommonData.passwordSalt.getBytes()).validate(0);
            if (!validate) {
                throw new Exception();
            }

            JWT jwt = JWT.of(token);
            localUser.setId(Convert.toInt(jwt.getPayload("id")));
            localUser.setNickname(Convert.toStr(jwt.getPayload("nickname")));
            localUser.setAvatar(Convert.toStr(jwt.getPayload("avatar")));

        } catch (Exception e) {
            return null;
        }

        return localUser;
    }

    private static HttpServletRequest getCurrentRequest() {
        // 注意：非 Web 环境（如异步线程、定时任务）会返回 null
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest();
        }
        throw new IllegalStateException("No active HTTP request");
    }
}
