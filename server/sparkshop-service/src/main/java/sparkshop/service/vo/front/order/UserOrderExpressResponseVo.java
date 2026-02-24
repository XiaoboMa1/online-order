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
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(title = "用户订单物流信息响应参数")
public class UserOrderExpressResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "快递名称")
    private String deliveryName;

    @Schema(title = "快递编号")
    private String deliveryCode;

    @Schema(title = "快递单号")
    private String deliveryNo;

    @Schema(title = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(title = "物流轨迹列表")
    private List<ExpressTraceVo> traceList;

    @Schema(title = "是否签收")
    private String issign;

    @Schema(title = "快递公司名称")
    private String expName;

    @Schema(title = "快递公司网站")
    private String expSite;

    @Schema(title = "快递公司电话")
    private String expPhone;

    @Schema(title = "快递公司logo")
    private String logo;

    @Schema(title = "快递员姓名")
    private String courier;

    @Schema(title = "快递员电话")
    private String courierPhone;

    @Schema(title = "更新时间")
    private String updateTime;

    @Schema(title = "运输时间")
    private String takeTime;

    @Schema(title = "收货地址")
    private String address;

    @Schema(title = "物流状态")
    private String deliverystatus;

    @Data
    @Schema(title = "物流轨迹信息")
    public static class ExpressTraceVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "轨迹时间")
        private LocalDateTime time;

        @Schema(title = "轨迹描述")
        private String desc;

        @Schema(title = "当前状态")
        private String status;
    }
}