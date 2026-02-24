// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.website;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "图片表vo")
public class ComImagesVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "资源id")
    private Integer id;
    
    @Schema(title = "所属分类id")
    @JsonProperty(value = "cate_id")
    private Integer cateId;

    @Schema(title = "图片名称")
    private String name;

    @Schema(title = "文件标识")
    private String sha1;

    @Schema(title = "绝对地址")
    private String url;

    @Schema(title = "物理地址")
    private String path;

    @Schema(title = "存储引擎")
    private String type;

    @Schema(title = "创建时间")
    @JsonProperty(value = "create_time")
    private LocalDateTime createTime;
}