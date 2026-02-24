// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.seckill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "秒杀商品信息请求Vo")
public class SeckillGoodsInfoRequestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单数据列表")
    private List<OrderDataVo> orderData;

    @Data
    @Schema(title = "订单数据Vo")
    public static class OrderDataVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "活动ID")
        private Integer id;

        @Schema(title = "购买数量")
        private Integer num;

        @Schema(title = "规格SKU")
        private String rule;
    }
}