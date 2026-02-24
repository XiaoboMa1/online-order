// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI swaggerOpenApi() {
        return new OpenAPI()
                .info(new Info().title("SparkShop 开源商城API")
                        .description("SparkShop(星火商城)B2C商城是基于Springboot3 + MySQL 8 + Element UI的开源免费可商用的高性能商城系统；" +
                                "包含小程序商城、H5商城、公众号商城、PC商城、APP，支持页面diy、秒杀、优惠券、积分、分销、会员等级。方便二次开发。")
                        .contact(new Contact().name("授权咨询QQ: 1902822973").email("1902822973@qq.com"))
                        .version("v1.0.0"));
    }
}


