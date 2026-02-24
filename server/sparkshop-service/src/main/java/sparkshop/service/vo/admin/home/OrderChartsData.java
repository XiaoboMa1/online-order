// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.home;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(title = "订单统计vo")
public class OrderChartsData {

    @Schema(title = "订单金额数据")
    private List<BigDecimal> amountData;

    @Schema(title = "订单数量数据")
    private List<BigDecimal> numData;

    @Schema(title = "订单统计时间线")
    private List<String> timeLine;
}
