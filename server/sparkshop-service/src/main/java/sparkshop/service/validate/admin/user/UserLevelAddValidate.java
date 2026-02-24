// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "用户等级添加")
public class UserLevelAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "等级名称不能为空")
    @Length(min = 2, max = 20, message = "等级名称必须在2~20个字符内")
    @Schema(title = "等级名称")
    private String title;

    @Min(value = 0, message = "等级值最少为0")
    @Schema(title = "等级值")
    private Integer level;

    @Min(value = 0, message = "解锁经验值最少为0")
    @Schema(title = "解锁经验值")
    private Integer experience;

    @Schema(title = "背景图")
    private GoodsAddValidate.ImageItem cardBg;

    @Schema(title = "图标")
    private GoodsAddValidate.ImageItem icon;

    @Schema(title = "享受折扣")
    private BigDecimal discount;

    @Range(min = 1 , max = 2, message = "状态")
    @Schema(title = "状态")
    private Integer status;

    @NotEmpty(message = "等级说明不能为空")
    @Length(min = 2, max = 55, message = "等级说明必须在2~55个字符内")
    @Schema(title = "等级说明")
    private String remark;
}
