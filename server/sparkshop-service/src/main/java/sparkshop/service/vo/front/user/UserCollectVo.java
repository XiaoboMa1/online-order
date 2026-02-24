// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户收藏VO")
public class UserCollectVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "收藏ID")
    private Integer id;

    @Schema(title = "商品ID")
    @JsonProperty("goods_id")
    private Integer goodsId;

    @Schema(title = "商品名称")
    @JsonProperty("goods_name")
    private String goodsName;

    @Schema(title = "商品图片")
    @JsonProperty("goods_pic")
    private String goodsPic;

    @Schema(title = "商品价格")
    private BigDecimal price;

    @Schema(title = "用户ID")
    @JsonProperty("user_id")
    private Integer userId;

    @Schema(title = "收藏时间")
    @JsonProperty("create_time")
    private String createTime;

    @Schema(title = "更新时间")
    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}