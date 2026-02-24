// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.order;

import cn.hutool.json.JSONObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

@Data
@Schema(title = "订单详情展示Vo")
public class OrderDetailDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "物流接口返回的数据")
    private JSONObject detail;

    @Schema(title = "订单信息")
    private OrderDetailInfoVo info;

    @Schema(title = "支付方式")
    private Map<Integer, String> payWay;

    @Schema(title = "订单退款信息")
    private RefundDataVo refund;

    @Schema(title = "退款金额")
    @JsonProperty("refund_amount")
    private BigDecimal refundAmount;

    @Schema(title = "状态")
    private Map<Integer, String> status;
}
