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

/**
 * 支付创建响应VO
 */
@Data
@Schema(title = "支付创建响应")
public class PaymentCreateResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "是否成功")
    private Boolean success;

    @Schema(title = "错误码")
    private String errorCode;

    @Schema(title = "错误信息")
    private String errorMessage;

    @Schema(title = "商户订单号")
    private String outTradeNo;

    @Schema(title = "第三方交易号")
    private String tradeNo;

    @Schema(title = "支付方式", description = "1:微信 2:支付宝")
    private Integer payType;

    @Schema(title = "支付表单", description = "用于PC扫码支付的表单HTML")
    private String payForm;

    @Schema(title = "二维码链接", description = "用于PC扫码支付的二维码链接")
    private String qrCode;

    @Schema(title = "支付链接", description = "用于H5支付的跳转链接")
    private String payUrl;

    @Schema(title = "小程序支付参数", description = "用于小程序支付的参数")
    private String miniPayParams;

    @Schema(title = "APP支付参数", description = "用于APP支付的参数")
    private String appPayParams;

    @Schema(title = "预支付交易会话ID", description = "微信支付预支付交易会话ID")
    private String prepayId;

    @Schema(title = "原始响应数据", description = "第三方支付平台返回的原始数据")
    private String rawData;
}