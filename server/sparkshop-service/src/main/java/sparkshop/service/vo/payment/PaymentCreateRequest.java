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
 * 支付创建请求VO
 */
@Data
@Schema(title = "支付创建请求")
public class PaymentCreateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商户订单号", description = "商户系统内部订单号，要求32个字符内，只能是数字、大小写字母_-|且在同一个商户下唯一")
    private String outTradeNo;

    @Schema(title = "订单总金额", description = "单位为元，精确到小数点后两位，取值范围[0.01,100000000]")
    private BigDecimal totalAmount;

    @Schema(title = "订单标题", description = "商品的标题/交易标题/订单标题/订单关键字等")
    private String subject;

    @Schema(title = "订单描述", description = "对交易或商品的描述")
    private String body;

    @Schema(title = "用户标识", description = "用户在商户appid下的唯一标识")
    private String openid;

    @Schema(title = "终端IP", description = "用户终端IP")
    private String clientIp;

    @Schema(title = "回调通知地址", description = "支付成功后的回调通知地址")
    private String notifyUrl;

    @Schema(title = "前端跳转地址", description = "支付成功后的前端跳转地址")
    private String returnUrl;

    @Schema(title = "证书路径")
    private String certPath;
}