// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(name = "用户充值查询Vo")
public class UserBalanceRechargeQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(name = "充值人id")
    private Integer userId;

    @Schema(name = "充值状态")
    private Integer status;

    @Schema(name = "充值日期")
    private String date;

    @Schema(name = "页码")
    private long page;

    @Schema(name = "每页大小")
    private long limit;
}