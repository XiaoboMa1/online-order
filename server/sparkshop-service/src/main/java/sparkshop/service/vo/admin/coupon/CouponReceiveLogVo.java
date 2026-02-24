// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.coupon;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "优惠券领取详情vo")
public class CouponReceiveLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "id")
    private Integer id;

    @Schema(title =  "类型 1:店铺券 2:平台券")
    private Integer type;

    @Schema(title =  "优惠券码")
    private String code;

    @Schema(title =  "优惠券id")
    @JsonProperty("coupon_id")
    private Integer couponId;

    @Schema(title =  "优惠券名称")
    @JsonProperty("coupon_name")
    private String couponName;

    @Schema(title =  "关联订单的id")
    @JsonProperty("order_id")
    private Integer orderId;

    @Schema(title =  "领取人id")
    @JsonProperty("user_id")
    private Integer userId;

    @Schema(title =  "领取人名")
    @JsonProperty("user_name")
    private String userName;

    @Schema(title =  "状态 1:未使用 2:已使用 3:已过期")
    private Integer status;

    @Schema(title =  "状态 1:未使用 2:已使用 3:已过期")
    @JsonProperty("status_txt")
    private String statusTxt;

    @Schema(title =  "使用时间")
    @JsonProperty("used_time")
    private LocalDateTime usedTime;

    @Schema(title =  "有效期开始")
    @JsonProperty("start_time")
    private LocalDateTime startTime;

    @Schema(title =  "有效期结束")
    @JsonProperty("end_time")
    private LocalDateTime endTime;

    @Schema(title =  "来源 1:领取 2:商家赠送 3:平台赠送")
    private Integer source;

    @Schema(title =  "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;

    @Schema(title =  "更新时间")
    @JsonProperty("update_time")
    private LocalDateTime updateTime;

    @Schema(title =  "优惠券信息")
    private CouponVo coupon;
}