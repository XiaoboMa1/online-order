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

@Data
@Schema(title = "余额记录列表请求VO")
public class BalanceLogListRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "类型 1:购买消耗  2:其他(退款退回,后台修改,自己充值)")
    private Integer type;

    @Schema(title = "每页数量")
    private Integer limit = 10;

    @Schema(title = "页码")
    private Integer page = 1;
}