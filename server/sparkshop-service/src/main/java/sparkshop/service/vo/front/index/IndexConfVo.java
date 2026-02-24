// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.index;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商城配置Vo")
public class IndexConfVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "是否代理 1:是 0:否")
    private Integer agent;

    @Schema(title = "是否优惠券 1:是 0:否")
    private Integer coupon;

    @Schema(title = "用户vip开启 1:是 0:否")
    private Integer userVip;
}
