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
@Schema(title = "订单管理Vo")
public class OrderQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单类型")
    private Integer type;

    @Schema(title = "订单状态")
    private Integer status;

    @Schema(title = "支付状态")
    private Integer pay_status;

    @Schema(title = "订单号")
    private String order_no;

    @Schema(title = "支付单号")
    private String pay_order_no;

    @Schema(title = "支付方式")
    private Integer pay_way;

    @Schema(title = "用户ID")
    private Integer user_id;

    @Schema(title = "下单时间")
    private List<String> create_time;

    @Schema(title = "导出的excel分页")
    private Integer excel_page;

    @Schema(title = "步骤")
    private Integer step;

    @Schema(title = "分页")
    private long page;

    @Schema(title = "每页大小")
    private long limit;
}
