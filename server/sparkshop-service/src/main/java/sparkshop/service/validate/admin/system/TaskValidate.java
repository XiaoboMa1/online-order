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

@Data
@Schema(title = "定时任务")
public class TaskValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "id")
    private Integer id;

    @Schema(title = "定时任务标题")
    @NotEmpty(message = "任务标题不能为空")
    private String title;

    @Schema(title = "cron脚本")
    @NotEmpty(message = "cron脚本不能为空")
    private String frequency;

    @Schema(title = "排序值")
    private Integer sort;

    @Schema(title = "状态")
    private Integer status;
}
