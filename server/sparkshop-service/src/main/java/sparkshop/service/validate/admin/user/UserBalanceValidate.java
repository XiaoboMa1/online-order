// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "用户余额验证")
public class UserBalanceValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "变更余额")
    @Min(value = 1, message = "变更余额必须大于1")
    private BigDecimal balance;

    @Schema(title = "变更类型")
    private Integer type;

    @Schema(title = "变更用户id")
    private Integer userId;
}
