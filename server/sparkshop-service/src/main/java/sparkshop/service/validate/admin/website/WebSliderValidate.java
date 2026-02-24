// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.website;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "幻灯校验器")
public class WebSliderValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @NotEmpty(message = "幻灯名不能为空")
    @Schema(title = "幻灯名")
    private String name;

    @Schema(title = "图片")
    private GoodsAddValidate.ImageItem picUrl;

    @Schema(title = "位置")
    private Integer position;

    @Schema(title = "排序")
    private Integer sort;

    @NotEmpty(message = "链接地址不能为空")
    @Schema(title = "链接地址")
    private String targetUrl;

    @Schema(title = "链接类型")
    private Integer type;
}
