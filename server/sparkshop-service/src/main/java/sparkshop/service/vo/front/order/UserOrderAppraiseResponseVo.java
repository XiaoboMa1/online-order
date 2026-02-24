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

@Data
@Schema(title = "用户订单评价响应参数")
public class UserOrderAppraiseResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "订单ID")
    private Integer orderId;

    @Schema(title = "订单详情ID")
    private Integer orderDetailId;

    @Schema(title = "商品ID")
    private Integer goodsId;

    @Schema(title = "商品名称")
    private String goodsName;

    @Schema(title = "商品图片")
    private String goodsImage;

    @Schema(title = "规格")
    private String rule;

    @Schema(title = "数量")
    private Integer cartNum;

    @Schema(title = "价格")
    private BigDecimal price;

    @Schema(title = "是否评价")
    private Integer userComments;

    @Schema(title = "已评价的商品评论列表")
    private GoodsCommentVo comment;

    @Data
    @Schema(title = "商品评论信息")
    public static class GoodsCommentVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(title = "类型 1:好评 2:中评 3:差评")
        private Integer type;

        @Schema(title = "评论内容")
        private String content;

        @Schema(title = "评分 1-5星")
        private Integer descMatch;

        @Schema(title = "评论图片列表")
        private String pictures;

        @Schema(title = "评论时间")
        private LocalDateTime createTime;

        @Schema(title = "用户昵称")
        private String userName;
    }
}