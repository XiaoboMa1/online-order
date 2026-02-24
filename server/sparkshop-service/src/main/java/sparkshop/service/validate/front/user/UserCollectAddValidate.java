// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.front.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Schema(title = "用户收藏添加实体")
public class UserCollectAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "商品ID")
    @NotNull(message = "商品ID不能为空")
    private Integer goodsId;

    @Schema(title = "商品名称")
    @NotBlank(message = "商品名称不能为空")
    private String goodsName;

    @Schema(title = "商品图片")
    @NotBlank(message = "商品图片不能为空")
    private String goodsPic;

    @Schema(title = "商品价格")
    @NotNull(message = "商品价格不能为空")
    private BigDecimal price;
}