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

@Data
@Schema(title = "首页统计订单看板vo")
public class OrderData {

    @Schema(title = "日比例")
    private String dayRatio;

    @Schema(title = "月份数据")
    private BigDecimal monthData;

    @Schema(title = "周比例")
    private String weekRatio;

    @Schema(title = "昨日数据")
    private BigDecimal todayData;
}
