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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Schema(title = "秒杀商品信息Vo")
public class SeckillGoodsInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "支付方式映射")
    private Object payWayMap;

    @Schema(title = "默认支付方式")
    private String payWay;

    @Schema(title = "商品列表")
    private List<SeckillGoodsVo> goodsList;

    @Data
    @Schema(title = "秒杀商品Vo")
    public static class SeckillGoodsVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品类型")
        private Integer type;

        @Schema(title = "商品图片")
        private String image;

        @Schema(title = "规格SKU")
        private String sku;

        @Schema(title = "秒杀价格")
        private BigDecimal price;

        @Schema(title = "商品名称")
        private String name;

        @Schema(title = "购买数量")
        private Integer num;
    }
}