// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "订单过期快检表实体")
public class OrderOverdue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单id")
    private Integer orderId;

    @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单 5:余额充值订单 6:积分支付订单")
    private Integer type;

    @Schema(title = "过期时间")
    private LocalDateTime overdueTime;
}