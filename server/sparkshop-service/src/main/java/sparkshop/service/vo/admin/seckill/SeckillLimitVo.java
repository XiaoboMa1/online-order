// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Builder
@Data
@Schema(title = "秒杀限制vo")
public class SeckillLimitVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "单次购买数")
    private Integer onceBuyNum;

    @Schema(title = "累计购买数")
    private Integer totalBuyNum;

    @Schema(title = "活动开始时间")
    private String startTime;

    @Schema(title = "活动结束时间")
    private String endTime;

    @Schema(title = "开始的小时数据")
    private List<Integer> startHour;
}
