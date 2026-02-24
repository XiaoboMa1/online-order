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
import java.util.List;

@Data
@Schema(title = "用户订单评价请求参数")
public class UserOrderAppraiseRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "订单详情ID")
    private Integer orderDetailId;

    @Schema(title = "评价内容")
    private String content;

    @Schema(title = "评分 1-5星")
    private Integer descMatch;

    @Schema(title = "评价图片列表")
    private String pictures;

    @Schema(title = "评价类型 1:好评 2:中评 3:差评")
    private Integer type;
}