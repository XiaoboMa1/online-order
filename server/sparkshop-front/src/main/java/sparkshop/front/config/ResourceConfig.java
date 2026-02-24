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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ResourceConfig implements WebMvcConfigurer {

    @Value("${upload.upload-path}/")
    private String uploadPath;

    @Autowired
    private LoginInterceptor loginInterceptor;

   @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**").addResourceLocations("file:" + uploadPath);
        WebMvcConfigurer.super.addResourceHandlers(registry);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录不拦截
        registry.addInterceptor(loginInterceptor)
                .excludePathPatterns("/images/**", "/api/login/**", "/api/index/**", "/home/**", "/static/**", "/api/article/**", "/api/category/**", "/api/user/index", "/api/notify/**")
                .excludePathPatterns("/api/seckill/**", "/api/goods/detail", "/api/comments/getComments", "/api/cart/list", "/api/cart/cartNum", "/api/coupon/getCanReceiveList")
                .excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**");
    }

}
