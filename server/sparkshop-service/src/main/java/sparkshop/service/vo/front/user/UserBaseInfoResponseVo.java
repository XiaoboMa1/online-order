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
@Schema(title = "用户基础信息响应VO")
public class UserBaseInfoResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "用户信息")
    private UserInfoVo userInfo;

    @Schema(title = "配置信息")
    private ConfigVo config;

    @Schema(title = "等级信息")
    private LevelInfoVo levelInfo;

    @Schema(title = "订单栏统计")
    private OrderBarVo orderBar;

    @Schema(title = "用户收藏数量")
    @JsonProperty("userCollection")
    private Integer userCollection;

    @Schema(title = "订单数量")
    @JsonProperty("orderNum")
    private Integer orderNum;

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

        @Schema(title = "是否分销员")
        @JsonProperty("is_agent")
        private Integer isAgent;

        @Schema(title = "优惠券数量")
        @JsonProperty("couponNum")
        private Integer couponNum;
    }

    @Data
    @Schema(title = "配置信息")
    public static class ConfigVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "用户VIP功能是否开启")
        @JsonProperty("userVip")
        private Integer userVip;

        @Schema(title = "优惠券功能是否开启")
        private Integer coupon;

        @Schema(title = "积分功能是否开启")
        private Integer integral;
    }

    @Data
    @Schema(title = "等级信息")
    public static class LevelInfoVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "等级ID")
        private Integer id;

        @Schema(title = "等级名称")
        private String title;

        @Schema(title = "等级值")
        private Integer level;

        @Schema(title = "享受折扣")
        private BigDecimal discount;

        @Schema(title = "经验值")
        private Integer experience;

        @Schema(title = "图标")
        private String icon;

        @Schema(title = "会员等级背景图")
        @JsonProperty("card_bg")
        private String cardBg;

        @Schema(title = "状态")
        private Integer status;

        @Schema(title = "等级说明")
        private String remark;

        @Schema(title = "创建时间")
        @JsonProperty("create_time")
        private String createTime;

        @Schema(title = "更新时间")
        @JsonProperty("update_time")
        private String updateTime;

        @Schema(title = "下一等级所需经验值")
        @JsonProperty("next_experience")
        private Integer nextExperience;
    }

    @Data
    @Schema(title = "订单栏统计")
    public static class OrderBarVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "待支付订单数")
        @JsonProperty("unPaid")
        private Integer unPaid;

        @Schema(title = "待发货订单数")
        @JsonProperty("unExpress")
        private Integer unExpress;

        @Schema(title = "待收货订单数")
        @JsonProperty("unReceive")
        private Integer unReceive;

        @Schema(title = "待评价订单数")
        @JsonProperty("unAppraise")
        private Integer unAppraise;

        @Schema(title = "退款订单数")
        private Integer refund;
    }
}