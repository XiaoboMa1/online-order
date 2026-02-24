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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(title = "资源图片分类vo")
public class ComImagesCateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title =  "图片分类id")
    private Integer id;

    @Schema(title =  "上级分类id")
    private Integer pid;

    @Schema(title =  "分类名")
    private String name;

    @Schema(title =  "子项目")
    private List<ComImagesCateVo> children;
}