// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.coupon;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@Schema(title = "我的优惠券响应VO")
public class MyCouponListResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "优惠券名称")
    private String name;

    @Schema(title = "类型 1:满减券 2:折扣券")
    private Integer type;

    @Schema(title = "优惠券面额")
    private BigDecimal amount;

    @Schema(title = "有效期类型 1:固定日期 2:领取之后")
    private Integer validityType;

    @Schema(title = "开始日期")
    private LocalDateTime startTime;

    @Schema(title = "结束时间")
    private LocalDateTime endTime;

    @Schema(title = "领取之后的有效期天数")
    private Integer receiveUsefulDay;

    @Schema(title = "是否有门槛 1:是 2:否")
    private Integer isThreshold;

    @Schema(title = "门槛金额")
    private BigDecimal thresholdAmount;

    @Schema(title = "折扣")
    private BigDecimal discount;

    @Schema(title = "优惠券状态 1:未使用 2:已使用 3:已过期")
    private Integer status;

    @Schema(title = "使用时间")
    private LocalDateTime usedTime;
}