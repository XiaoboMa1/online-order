// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "秒杀时间段校验")
public class SeckillTimeAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "开启时间")
    private Integer startHour;

    @Schema(title = "持续时间")
    private Integer continueHour;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "排序值")
    private Integer sort;
}
