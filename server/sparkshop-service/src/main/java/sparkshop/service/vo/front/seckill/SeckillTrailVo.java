// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "秒杀试算Vo")
public class SeckillTrailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "总价")
    private BigDecimal totalPrice;

    @Schema(title = "邮费")
    private BigDecimal postage;

    @Schema(title = "实付金额")
    private BigDecimal realPay;

    @Schema(title = "用户余额")
    private BigDecimal userBalance;

    @Schema(title = "商品单价")
    private BigDecimal price;
}