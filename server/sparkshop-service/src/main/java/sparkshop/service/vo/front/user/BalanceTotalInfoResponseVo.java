// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "余额统计信息响应VO")
public class BalanceTotalInfoResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "当前余额")
    private BigDecimal balance;

    @Schema(title = "累计充值金额")
    private BigDecimal rechargeAmount;

    @Schema(title = "累计消费金额")
    private BigDecimal spendAmount;
}