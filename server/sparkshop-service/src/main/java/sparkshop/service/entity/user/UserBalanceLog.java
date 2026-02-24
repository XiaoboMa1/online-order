// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户余额变动记录实体")
public class UserBalanceLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "类型 1:购买消耗  2:退款退回 3:后台修改 4:自己充值")
    private Integer type;

    @Schema(title = "用户id")
    private Integer userId;

    @Schema(title = "变动余额")
    private BigDecimal balance;

    @Schema(title = "关联的订单id")
    private Integer orderId;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "变动事由")
    private String remark;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @TableField(exist = false)
    private BigDecimal spendAmount;

    @TableField(exist = false)
    private BigDecimal rechargeAmount;
}