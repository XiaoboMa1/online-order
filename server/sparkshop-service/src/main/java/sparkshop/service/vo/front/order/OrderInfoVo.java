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

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "订单信息响应参数")
public class OrderInfoVo implements Serializable {

    @Schema(title = "订单ID")
    private Integer id;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "支付方式 1:微信 2:支付宝 3:余额")
    private Integer payWay;

    @Schema(title = "支付价格")
    private BigDecimal payPrice;

    @Schema(title = "支付状态 1:待支付 2:已支付 3:已退款 4:部分退款 5:部分支付 6:支付异常")
    private Integer payStatus;
}