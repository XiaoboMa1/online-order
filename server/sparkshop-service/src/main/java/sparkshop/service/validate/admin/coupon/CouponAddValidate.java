// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.coupon;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(title = "优惠券添加/编辑实体")
public class CouponAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "优惠券名")
    @NotEmpty(message = "优惠券名不能为空")
    private String name;

    @Schema(title = "优惠券类型")
    private Integer type;

    @Schema(title = "折扣")
    private BigDecimal discount;

    @Schema(title = "折扣金额")
    private BigDecimal amount;

    @Schema(title = "最大折扣金额")
    private BigDecimal maxDiscountAmount;

    @Schema(title = "领取限制")
    private Integer isLimitNum;

    @Schema(title = "最大发行量")
    private Integer totalNum;

    @Schema(title = "最大领取量")
    private Integer maxReceiveNum;

    @Schema(title = "是否有门槛")
    private Integer isThreshold;

    @Schema(title = "门槛金额")
    private BigDecimal thresholdAmount;

    @Schema(title = "有效期类型")
    private Integer validityType;

    @Schema(title = "有效期天数")
    private Integer receiveUsefulDay;

    @Schema(title = "有效期日期")
    private List<String> datetimeRange;

    @Schema(title = "参与商品")
    private Integer joinGoods;

    @Schema(title = "关联的实际商品")
    private List<Integer> selectedGoods;
}
