// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.payment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 退款响应VO
 */
@Data
@Schema(title = "退款响应")
public class RefundResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "是否成功")
    private Boolean success;

    @Schema(title = "错误码")
    private String errorCode;

    @Schema(title = "错误信息")
    private String errorMessage;

    @Schema(title = "商户退款单号")
    private String outRefundNo;

    @Schema(title = "第三方退款单号")
    private String refundNo;

    @Schema(title = "商户订单号")
    private String outTradeNo;

    @Schema(title = "第三方交易号")
    private String tradeNo;

    @Schema(title = "退款金额", description = "单位为元，精确到小数点后两位")
    private BigDecimal refundAmount;

    @Schema(title = "退款状态", description = "退款状态")
    private String refundStatus;

    @Schema(title = "退款渠道", description = "退款渠道")
    private String refundChannel;

    @Schema(title = "退款入账账户", description = "退款入账账户")
    private String refundRecvAccount;

    @Schema(title = "退款原因", description = "退款的原因说明")
    private String refundReason;

    @Schema(title = "退款创建时间", description = "退款创建时间")
    private String refundCreateTime;

    @Schema(title = "退款成功时间", description = "退款成功时间")
    private String refundSuccessTime;

    @Schema(title = "原始响应数据", description = "第三方支付平台返回的原始数据")
    private String rawData;
}