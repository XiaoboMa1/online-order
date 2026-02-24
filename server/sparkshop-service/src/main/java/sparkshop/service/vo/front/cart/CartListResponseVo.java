// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(title = "购物车列表响应参数")
public class CartListResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "总记录数")
    private Long total;

    @Schema(title = "每页数量")
    private Long perPage;

    @Schema(title = "当前页码")
    private Long currentPage;

    @Schema(title = "最后一页页码")
    private Integer lastPage;

    @Schema(title = "数据列表")
    private List<CartItemVo> data;

    @Schema(title = "是否有更多数据")
    private Boolean hasMore;

    @Data
    @Schema(title = "购物车商品项")
    public static class CartItemVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "购物车ID")
        private Integer id;

        @Schema(title = "商品ID")
        private Integer goodsId;

        @Schema(title = "商品标题")
        private String title;

        @Schema(title = "商品封面图片")
        private String images;

        @Schema(title = "商品原价")
        private BigDecimal originalPrice;

        @Schema(title = "商品销售价格")
        private BigDecimal price;

        @Schema(title = "购买数量")
        private Integer goodsNum;

        @Schema(title = "总价")
        private BigDecimal totalAmount;

        @Schema(title = "规格ID")
        private Integer ruleId;

        @Schema(title = "规格值")
        private String ruleText;

        @Schema(title = "创建时间")
        private String createTime;
    }
}