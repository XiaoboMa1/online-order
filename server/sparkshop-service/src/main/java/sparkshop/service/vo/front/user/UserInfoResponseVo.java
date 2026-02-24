// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "用户信息响应VO")
public class UserInfoResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "用户信息")
    @JsonProperty("userInfo")
    private UserInfoVo userInfo;

    @Schema(title = "版本号")
    private String version;

    @Data
    @Schema(title = "用户信息")
    public static class UserInfoVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "用户ID")
        private Integer id;

        @Schema(title = "用户编码")
        private String code;

        @Schema(title = "OpenID")
        @JsonProperty("open_id")
        private String openId;

        @Schema(title = "昵称")
        private String nickname;

        @Schema(title = "头像")
        private String avatar;

        @Schema(title = "显示头像")
        private String showAvatar;

        @Schema(title = "VIP等级")
        @JsonProperty("vip_level")
        private Integer vipLevel;

        @Schema(title = "经验值")
        private Integer experience;

        @Schema(title = "余额")
        private BigDecimal balance;

        @Schema(title = "积分")
        private Integer integral;

        @Schema(title = "手机号")
        private String phone;
    }
}