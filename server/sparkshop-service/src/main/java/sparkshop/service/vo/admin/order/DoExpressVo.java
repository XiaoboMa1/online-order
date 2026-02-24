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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "发货请求Vo")
public class DoExpressVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "发货类型 1:快递发货 2:无需快递")
    private String type;

    @Schema(title = "快递公司名称")
    private String deliveryName;

    @Schema(title = "快递公司编码")
    private String deliveryCode;

    @Schema(title = "快递单号")
    private String deliveryNo;

    @Schema(title = "是否拆单")
    private Boolean splitOrder;

    @Schema(title = "订单详情ID列表")
    private List<Integer> orderDetailIds;
}