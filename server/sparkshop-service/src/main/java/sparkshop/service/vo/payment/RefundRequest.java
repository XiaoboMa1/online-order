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
 * 退款请求VO
 */
@Data
@Schema(title = "退款请求")
public class RefundRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商户退款单号", description = "商户系统内部的退款单号，商户系统内部唯一，只能是数字、大小写字母_-|")
    private String outRefundNo;

    @Schema(title = "商户订单号", description = "原支付交易对应的商户订单号")
    private String outTradeNo;

    @Schema(title = "第三方交易号", description = "原支付交易对应的第三方支付订单号")
    private String tradeNo;

    @Schema(title = "退款金额", description = "需要退款的金额，单位为元，精确到小数点后两位")
    private BigDecimal refundAmount;

    @Schema(title = "支付金额", description = "支付金额，单位为元，精确到小数点后两位")
    private BigDecimal payPrice;

    @Schema(title = "退款原因", description = "退款的原因说明")
    private String refundReason;

    @Schema(title = "退款回调地址", description = "退款结果通知回调地址")
    private String notifyUrl;

    @Schema(title = "退款资金来源", description = "退款资金来源")
    private String refundAccount;

    @Schema(title = "扩展参数", description = "业务扩展参数")
    private String extendParams;

    @Schema(title = "证书路径")
    private String certPath;
}