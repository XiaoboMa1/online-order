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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "订单状态历史纪录实体")
public class OrderStatusChangeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "自增id")
    private Integer id;

    @Schema(title = "订单id")
    @JsonProperty("order_id")
    private Integer orderId;

    @Schema(title = "原始状态")
    @JsonProperty("original_status")
    private Integer originalStatus;

    @Schema(title = "最新状态")
    @JsonProperty("new_status")
    private Integer newStatus;

    @Schema(title = "操作描述")
    private String msg;

    @Schema(title = "创建-用户id")
    @JsonProperty("operator_id")
    private Integer operatorId;

    @Schema(title = "创建人-姓名")
    @JsonProperty("operator_name")
    private String operatorName;

    @Schema(title = "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;
}