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
@Schema(title = "订单评价实体")
public class OrderComment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "订单id")
    private Integer orderId;

    @Schema(title = "商品详情id")
    private Integer orderDetailId;

    @Schema(title = "关联的产品的id")
    private Integer goodsId;

    @Schema(title = "评论的商品名")
    private String goodsName;

    @Schema(title = "类型 1:好评 2:中评 3:差评")
    private Integer type;

    @Schema(title = "描述是否相符 1~5")
    private Integer descMatch;

    @Schema(title = "sku")
    private String sku;

    @Schema(title = "评价内容")
    private String content;

    @Schema(title = "评价图")
    private String pictures;

    @Schema(title = "评价人id")
    private Integer userId;

    @Schema(title = "评价人名")
    private String userName;

    @Schema(title = "评论人头像")
    private String userAvatar;

    @Schema(title = "评价时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}