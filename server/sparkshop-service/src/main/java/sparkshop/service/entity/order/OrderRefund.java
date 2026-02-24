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
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "订单退款表实体")
public class OrderRefund implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "订单表ID")
    private Integer orderId;

    @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
    private Integer orderType;

    @Schema(title = "订单号")
    private String orderNo;

    @Schema(title = "退款订单号")
    private String refundOrderNo;

    @Schema(title = "用户UID")
    private Integer userId;

    @Schema(title = "用户名")
    private String userName;

    @Schema(title = "步骤号")
    private Integer step;

    @Schema(title = "退款申请类型 1:仅退款 2:退货退款")
    private Integer refundType;

    @Schema(title = "退款方式 1:整单退 2:退部分")
    private Integer refundWay;

    @Schema(title = "退款件数")
    private Integer refundNum;

    @Schema(title = "申请退款金额")
    private BigDecimal refundPrice;

    @Schema(title = "已退款金额")
    private BigDecimal refundedPrice;
    
    @Schema(title = "退款电话")
    private String refundPhone;

    @Schema(title = "退货快递单号")
    private String refundExpress;

    @Schema(title = "退货快递名称")
    private String refundExpressName;

    @Schema(title = "申请退款原因")
    private String applyRefundReason;

    @Schema(title = "退款图片")
    private String refundImg;

    @Schema(title = "不同意退款的原因")
    private String unrefundReason;

    @Schema(title = "备注")
    private String remark;

    @Schema(title = "处理时间")
    private LocalDateTime refundedTime;

    @Schema(title = "退款商品信息")
    private String applyRefundData;

    @Schema(title = "状态 1:待商家确认 2:通过 3:拒绝 4:取消")
    private Integer status;

    @Schema(title = "第三方支付返回信息")
    private String thirdReturnMsg;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}