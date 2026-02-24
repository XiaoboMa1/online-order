// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户等级表Vo")
public class UserLevelVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "等级ID")
    private Integer id;

    @Schema(title = "等级名称")
    private String title;

    @Schema(title = "等级值")
    private Integer level;

    @Schema(title = "享受折扣")
    private BigDecimal discount;

    @Schema(title = "经验值")
    private Integer experience;

    @Schema(title = "图标")
    private GoodsAddValidate.ImageItem icon;

    @Schema(title = "会员等级背景图")
    private GoodsAddValidate.ImageItem cardBg;

    @Schema(title = "是否显示 1:显示 2:隐藏")
    private Integer status;

    @Schema(title = "等级说明")
    private String remark;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}