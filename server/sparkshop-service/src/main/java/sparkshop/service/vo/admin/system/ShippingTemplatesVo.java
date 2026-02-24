// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.system;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "运费模板vo")
public class ShippingTemplatesVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "模板id")
    private Integer id;

    @Schema(title =  "运费模板名")
    private String name;

    @Schema(title =  "计费方式 1:按重量 2:按件数  3:按体积")
    private Integer type;

    @Schema(title =  "排序值，值越大越靠前")
    private Integer sort;

    @Schema(title =  "1:正常 2:删除")
    @JsonProperty("is_del")
    private Integer isDel;

    @Schema(title =  "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;

    @Schema(title =  "更新时间")
    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}