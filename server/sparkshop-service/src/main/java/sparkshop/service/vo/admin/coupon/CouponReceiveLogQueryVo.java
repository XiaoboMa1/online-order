// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.coupon;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "优惠券领取记录Vo")
public class CouponReceiveLogQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "类型")
    private Integer type;

    @Schema(title =  "领取人")
    private String userName;

    @Schema(title =  "状态")
    private Integer status;

    @Schema(title =  "页码")
    private long page;

    @Schema(title =  "每页数量")
    private long limit;
}
