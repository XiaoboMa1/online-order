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

@Data
@Schema(title = "用户订单列表请求参数")
public class UserOrderListRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单状态 1:待确认 2:待支付 3:待发货 4:待收货 5:部分发货 6:交易完成 7:已取消 8:已关闭 9:库存不足")
    private Integer status;

    @Schema(title = "页码")
    private Integer page = 1;

    @Schema(title = "每页数量")
    private Integer limit = 10;

    @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
    private Integer type;

    @Schema(title = "评价状态 1:未评价 2:已评价")
    private Integer userComments;

    @Schema(title = "退款状态 1:未退款 2:审批中 3:不可退款")
    private Integer refundStatus;

    @Schema(title = "关键词搜索")
    private String keywords;
}