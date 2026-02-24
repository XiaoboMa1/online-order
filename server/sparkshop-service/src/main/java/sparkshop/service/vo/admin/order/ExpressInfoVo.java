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
import java.util.List;

@Data
@Schema(title = "发货信息Vo")
public class ExpressInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "物流公司列表")
    private List<ExpressItemVo> express;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "商品类型")
    private Integer goodsType;

    @Data
    @Schema(title = "物流公司项")
    public static class ExpressItemVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "物流公司名称")
        private String name;

        @Schema(title = "物流公司编码")
        private String code;
    }
}