// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "退款审核Vo")
public class RefundCheckVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "退款ID", required = true)
    @NotNull(message = "退款ID不能为空")
    private Integer id;

    @Schema(title = "审核状态 1:同意 2:拒绝", required = true)
    @NotNull(message = "审核状态不能为空")
    private Integer status;

    @Schema(title = "退款金额")
    private BigDecimal refundPrice;

    @Schema(title = "拒绝原因")
    private String refundReason;
}