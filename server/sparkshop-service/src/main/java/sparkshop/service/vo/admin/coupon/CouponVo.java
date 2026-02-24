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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "优惠券Vo")
public class CouponVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "优惠券id")
    private Integer id;

    @Schema(title =  "优惠券名")
    private String name;

    @Schema(title =  "类型 1:满减券 2:折扣券")
    private Integer type;

    @Schema(title =  "折扣额")
    private BigDecimal discount;

    @Schema(title =  "最大优惠金额")
    private BigDecimal maxDiscountAmount;

    @Schema(title =  "优惠券面额")
    private BigDecimal amount;

    @Schema(title =  "是否限制发放数量 1:是 2:否")
    private Integer isLimitNum;

    @Schema(title =  "发放总数量")
    private Integer totalNum;

    @Schema(title =  "累计领取数量")
    private Integer receivedNum;

    @Schema(title =  "使用数量")
    private Integer usedNum;

    @Schema(title =  "每人最大领取数量")
    private Integer maxReceiveNum;

    @Schema(title =  "是否有门槛 1:是 2:否")
    private Integer isThreshold;

    @Schema(title =  "门槛金额")
    private BigDecimal thresholdAmount;

    @Schema(title =  "状态 1:进行中 2:已作废 3:已过期 4:已领完")
    private Integer status;

    @Schema(title =  "有效期类型 1:固定日期 2:领取之后")
    private Integer validityType;

    @Schema(title =  "开始日期")
    private LocalDateTime startTime;

    @Schema(title =  "结束时间")
    private LocalDateTime endTime;

    @Schema(title =  "领取之后的有效期天数")
    private Integer receiveUsefulDay;

    @Schema(title =  "商品参与方式 1:全部 2:指定商品")
    private Integer joinGoods;

    @Schema(title =  "创建时间")
    private LocalDateTime createTime;

    @Schema(title =  "更新时间")
    private LocalDateTime updateTime;

    @Schema(title =  "类型名")
    private String typeTxt;

    @Schema(title =  "状态名")
    private String statusTxt;
}