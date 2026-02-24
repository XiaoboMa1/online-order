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

@Data
@Schema(title = "首页统计数据vo")
public class HomeDataVo {

    @Schema(title = "订单数据")
    private OrderChartsData orderChartsData;

    @Schema(title = "订单环比数据")
    private OrderData orderData;

    @Schema(title = "用户浏览数据")
    private OrderData pvData;

    @Schema(title = "用户注册数据")
    private RegData regData;

    @Schema(title = "用户销售数据")
    private OrderData sellData;

    @Schema(title = "注册概览数据")
    private OrderData userData;
}
