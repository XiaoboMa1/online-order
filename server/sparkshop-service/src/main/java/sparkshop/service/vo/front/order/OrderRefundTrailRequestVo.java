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
import java.util.List;

@Data
@Schema(title = "退款试算请求参数")
public class OrderRefundTrailRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "订单详情ID，多个用逗号分隔")
    private String orderDetailId;

    @Schema(title = "退款数量数据")
    private List<OrderNumData> orderNumData;

    @Data
    @Schema(title = "订单数量数据")
    public static class OrderNumData implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;
        
        @Schema(title = "订单详情ID")
        private Integer orderDetailId;
        
        @Schema(title = "退款数量")
        private Integer num;
    }
}