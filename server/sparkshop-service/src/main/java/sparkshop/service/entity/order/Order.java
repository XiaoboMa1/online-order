// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.order;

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
@Schema(title = "订单主表实体")
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title ="订单id")
    private Integer id;

    @Schema(title ="拆单前父订单id")
    private Integer pid;

    @Schema(title ="订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
    private Integer type;

    @Schema(title ="订单号")
    private String orderNo;

    @Schema(title ="支付订单号")
    private String payOrderNo;

    @Schema(title ="下单用户")
    private Integer userId;

    @Schema(title ="订单商品数量")
    private Integer totalNum;

    @Schema(title ="邮费")
    private BigDecimal postage;

    @Schema(title ="订单总金额")
    private BigDecimal orderPrice;

    @Schema(title ="支付方式 1:微信 2:支付宝 3:余额")
    private Integer payWay;

    @Schema(title ="实际支付金额")
    private BigDecimal payPrice;

    @Schema(title ="实际支付邮费")
    private BigDecimal payPostage;

    @Schema(title ="会员优惠")
    private BigDecimal vipDiscount;

    @Schema(title ="优惠券累计抵扣金额")
    private BigDecimal couponAmount;

    @Schema(title ="支付状态 1:待支付 2:已支付 3:已退款 4:部分退款 5:部分支付 6:支付异常")
    private Integer payStatus;

    @Schema(title ="支付时间")
    private LocalDateTime payTime;

    @Schema(title ="发货时间")
    private LocalDateTime deliveryTime;

    @Schema(title ="取消时间")
    private LocalDateTime cancelTime;

    @Schema(title ="收货时间")
    private LocalDateTime receivedTime;

    @Schema(title ="关闭时间")
    private LocalDateTime closeTime;

    @Schema(title ="订单状态 1:待确认 2:待支付 3:待发货 4:待收货 5:部分发货 6:交易完成 7:已取消 8:已关闭 9:库存不足")
    private Integer status;

    @Schema(title ="订单来源")
    private String source;

    @Schema(title ="退款状态 1:未退款 2:审批中 3:不可退款")
    private Integer refundStatus;

    @Schema(title ="已退款金额")
    private BigDecimal refundedPrice;

    @Schema(title ="已退款数量")
    private Integer refundedNum;

    @Schema(title ="第三方返回信息")
    private String returnMsg;

    @Schema(title ="第三方支付订单号")
    private String thirdCode;

    @Schema(title ="快递名称")
    private String deliveryName;

    @Schema(title ="快递编号")
    private String deliveryCode;

    @Schema(title ="快递单号")
    private String deliveryNo;

    @Schema(title ="用户是否评价 1:未评价 2:已评价")
    private Integer userComments;

    @Schema(title ="用户备注")
    private String remark;

    @Schema(title ="后台是否删除 1:正常 2:删除")
    private Integer isDel;

    @Schema(title ="用户是否删除 1:正常 2:删除")
    private Integer userDel;

    @Schema(title ="赠送的经验值")
    private Integer experience;

    @Schema(title ="赠送的积分")
    private Integer integral;

    @Schema(title ="创建时间")
    private LocalDateTime createTime;

    @Schema(title ="更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private BigDecimal sumPayAmount;

    @TableField(exist = false)
    private BigDecimal totalDataNum;

    @TableField(exist = false)
    private String day;
}