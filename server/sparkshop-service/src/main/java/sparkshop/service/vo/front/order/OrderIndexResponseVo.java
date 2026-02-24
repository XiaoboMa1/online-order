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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Schema(title = "订单准备响应参数")
public class OrderIndexResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "购买商品列表")
    private List<BuyGoodsItem> buyGoods;

    @Schema(title = "订单轨迹")
    private String trail;

    @Schema(title = "购物车ID")
    private String cartIds;

    @Schema(title = "支付方式映射")
    private Object payWayMap;

    @Schema(title = "默认支付方式")
    private Object payWay;

    @Schema(title = "订单类型")
    private Integer type;

    @Schema(title = "会员配置")
    private VipConf vipConf;

    @Data
    @Schema(title = "购买商品项")
    public static class BuyGoodsItem implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品信息")
        private GoodsInfo goods;

        @Schema(title = "规格信息")
        private RuleInfo ruleInfo;

        @Schema(title = "购买数量")
        private Integer num;
    }

    @Data
    @Schema(title = "商品信息")
    public static class GoodsInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "商品ID")
        private Integer id;

        @Schema(title = "商品类型 1:实物 2:虚拟 3:卡密")
        private Integer type;

        @Schema(title = "商品名称")
        private String name;

        @Schema(title = "单位")
        private String unit;

        @Schema(title = "轮播图")
        private String sliderImage;

        @Schema(title = "规格 1:单规格 2:多规格")
        private Integer spec;

        @Schema(title = "销售价格")
        private BigDecimal price;
    }

    @Data
    @Schema(title = "规格信息")
    public static class RuleInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "规格ID")
        private Integer id;

        @Schema(title = "SKU")
        private String sku;

        @Schema(title = "图片")
        private String image;

        @Schema(title = "价格")
        private BigDecimal price;
    }

    @Data
    @Schema(title = "会员配置")
    public static class VipConf implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "用户等级是否开启")
        private String userLevelOpen;

        @Schema(title = "赠送积分")
        private String givePoints;

        @Schema(title = "签到赠送积分")
        private String signGivePoints;
    }
}