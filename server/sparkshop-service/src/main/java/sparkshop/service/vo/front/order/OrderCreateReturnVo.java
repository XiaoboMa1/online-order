// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
@Schema(title = "创建订单返回Vo")
public class OrderCreateReturnVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "支付单号")
    private String payOrderNo;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "试算数据")
    private OrderTrailResponseVo calcParam;

    @Schema(title = "订单商品列表")
    private Map<String, Map<String, Object>> orderGoodsList;
}
