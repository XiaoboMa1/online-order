// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.system;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "物流模板校验")
public class ShippingTemplatesValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "id")
    private Integer id;

    @NotEmpty(message = "模板名称不能为空")
    @Schema(title =  "模板名称")
    private String name;

    @Schema(title =  "排序值")
    private Integer sort;

    @Schema(title =  "类型")
    private Integer type;

    @NotEmpty(message = "地区数据不能为空")
    @Schema(title =  "模板名称")
    private List<String> areaId;

    @NotEmpty(message = "续重数量不能为空")
    @Schema(title =  "续重数量")
    private List<String> continueNum;

    @NotEmpty(message = "续重价格不能为空")
    @Schema(title =  "续重价格")
    private List<String> continuePrice;

    @NotEmpty(message = "首重数量不能为空")
    @Schema(title =  "首重数量")
    private List<String> first;

    @NotEmpty(message = "首重价格不能为空")
    @Schema(title =  "首重价格")
    private List<String> firstPrice;
}
