// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.coupon;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "优惠券领取详情实体")
public class CouponReceiveLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "优惠券码")
    private String code;

    @Schema(title = "优惠券id")
    private Integer couponId;

    @Schema(title = "优惠券名称")
    private String couponName;

    @Schema(title = "关联订单的id")
    private Integer orderId;

    @Schema(title = "领取人id")
    private Integer userId;

    @Schema(title = "领取人名")
    private String userName;

    @Schema(title = "状态 1:未使用 2:已使用 3:已过期")
    private Integer status;

    @Schema(title = "使用时间")
    private LocalDateTime usedTime;

    @Schema(title = "有效期开始")
    private LocalDateTime startTime;

    @Schema(title = "有效期结束")
    private LocalDateTime endTime;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}