// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(title = "退款试算响应参数")
public class OrderRefundTrailResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单信息")
    private OrderInfoVo orderInfo;

    @Schema(title = "订单商品列表")
    private List<OrderDetailVo> orderList;

    @Schema(title = "退款配置")
    private Map<String, String> refundConf;

    @Schema(title = "总退款数量")
    private Integer totalNum;

    @Schema(title = "是否可以选择数量")
    private Boolean canSelectNum;

    @Data
    @Schema(title = "订单信息")
    public static class OrderInfoVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "订单ID")
        private Integer id;

        @Schema(title = "订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单")
        private Integer type;

        @Schema(title = "支付状态")
        private Integer payStatus;

        @Schema(title = "退款状态")
        private Integer refundStatus;

        @Schema(title = "订单状态")
        private Integer status;

        @Schema(title = "收货时间")
        private String receivedTime;
    }

    @Data
    @Schema(title = "订单商品信息")
    public static class OrderDetailVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品ID")
        private Integer id;

        @Schema(title = "商品名称")
        private String goodsName;

        @Schema(title = "商品图片")
        private String logo;

        @Schema(title = "规格")
        private String rule;

        @Schema(title = "商品单价")
        private BigDecimal price;

        @Schema(title = "购买数量")
        private Integer cartNum;
    }
}