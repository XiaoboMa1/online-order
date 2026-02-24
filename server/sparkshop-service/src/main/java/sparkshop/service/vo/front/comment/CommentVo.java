// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.comment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(title = "前端评论响应VO")
public class CommentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @Schema(title = "订单id")
    @JsonProperty("order_id")
    private Integer orderId;

    @Schema(title = "商品详情id")
    @JsonProperty("order_detail_id")
    private Integer orderDetailId;

    @Schema(title = "关联的产品的id")
    @JsonProperty("goods_id")
    private Integer goodsId;

    @Schema(title = "评论的商品名")
    @JsonProperty("goods_name")
    private String goodsName;

    @Schema(title = "类型 1:好评 2:中评 3:差评")
    private Integer type;

    @Schema(title = "描述是否相符 1~5")
    @JsonProperty("desc_match")
    private Integer descMatch;

    @Schema(title = "卖家服务 1~5")
    @JsonProperty("seller_service")
    private Integer sellerService;

    @Schema(title = "物流服务 1~5")
    @JsonProperty("express_service")
    private Integer expressService;

    @Schema(title = "sku")
    private String sku;

    @Schema(title = "评价内容")
    private String content;

    @Schema(title = "评价图")
    private List<String> pictures;

    @Schema(title = "评价人id")
    @JsonProperty("user_id")
    private Integer userId;

    @Schema(title = "评价人名")
    @JsonProperty("user_name")
    private String userName;

    @Schema(title = "评论人头像")
    @JsonProperty("user_avatar")
    private String userAvatar;

    @Schema(title = "评价时间")
    @JsonProperty("create_time")
    private String createTime;

    @Schema(title = "更新时间")
    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}