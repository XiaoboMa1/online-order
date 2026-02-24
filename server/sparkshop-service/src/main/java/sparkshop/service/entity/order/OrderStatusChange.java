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
import java.time.LocalDateTime;

@Data
@Schema(title = "订单状态历史纪录实体")
public class OrderStatusChange implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "自增id")
    private Integer id;

    @Schema(title = "订单id")
    private Integer orderId;

    @Schema(title = "原始状态")
    private Integer originalStatus;

    @Schema(title = "最新状态")
    private Integer newStatus;

    @Schema(title = "操作描述")
    private String msg;

    @Schema(title = "创建-用户id")
    private Integer operatorId;

    @Schema(title = "创建人-姓名")
    private String operatorName;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}