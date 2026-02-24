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
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户余额充值订单实体")
public class UserBalanceRecharge implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "充值订单号")
    private String rechargeNo;

    @Schema(title = "支付订单号")
    private String payNo;

    @Schema(title = "充值用户")
    private Integer userId;

    @Schema(title = "充值用户名")
    private String username;

    @Schema(title = "充值金额")
    private BigDecimal amount;

    @Schema(title = "支付方式 1:微信 2:支付宝")
    private Integer payWay;

    @Schema(title = "状态 1:待支付 2:支付成功 3:支付失败 4:超时关闭")
    private Integer status;

    @Schema(title = "三方订单号")
    private String thirdNo;

    @Schema(title = "三方返回信息")
    private String returnMsg;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}