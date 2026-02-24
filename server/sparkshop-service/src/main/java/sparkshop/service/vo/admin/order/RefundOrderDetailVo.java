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
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(title = "退款详情Vo")
public class RefundOrderDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单信息")
    private OrderDetailInfoVo info;

    @Schema(title = "订单状态")
    private Map<Integer, String> status;

    @Schema(title = "支付方式")
    private Map<Integer, String> payWay;

    @Schema(title = "退款信息")
    private RefundInfoVo refund;

    @Schema(title = "退款图片")
    private List<String> imgJson;

    @Data
    @Schema(title = "退款信息")
    public static class RefundInfoVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "ID")
        private Integer id;

        @Schema(title = "订单ID")
        private Integer orderId;

        @Schema(title = "订单号")
        private String orderNo;

        @Schema(title = "退款单号")
        private String refundOrderNo;

        @Schema(title = "用户ID")
        private Integer userId;

        @Schema(title = "用户名")
        private String userName;

        @Schema(title = "步骤")
        private Integer step;

        @Schema(title = "步骤文本")
        private String stepTxt;

        @Schema(title = "退款类型 1:仅退款 2:退款退货")
        private Integer refundType;

        @Schema(title = "退款方式 1:整单退 2:部分退")
        private Integer refundWay;

        @Schema(title = "申请退款金额")
        private BigDecimal refundPrice;

        @Schema(title = "实际退款金额")
        private BigDecimal refundedPrice;

        @Schema(title = "退款数量")
        private Integer refundNum;

        @Schema(title = "申请退款原因")
        private String applyRefundReason;

        @Schema(title = "退款图片")
        private String refundImg;

        @Schema(title = "拒绝退款原因")
        private String unrefundReason;

        @Schema(title = "退货快递公司")
        private String refundExpressName;

        @Schema(title = "退货快递单号")
        private String refundExpress;

        @Schema(title = "退款时间")
        private String refundedTime;

        @Schema(title = "状态文本")
        private String statusTxt;

        @Schema(title = "状态")
        private Integer status;

        @Schema(title = "备注")
        private String remark;

        @Schema(title = "第三方返回信息")
        private String thirdReturnMsg;

        @Schema(title = "申请退款数据")
        private String applyRefundData;

        @Schema(title = "创建时间")
        private String createTime;

        @Schema(title = "更新时间")
        private String updateTime;
    }
}