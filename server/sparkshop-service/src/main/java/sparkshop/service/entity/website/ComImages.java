// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.website;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "图片表实体")
public class ComImages implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "资源id")
    private Integer id;

    @Schema(title = "所属分类id")
    private Integer cateId;

    @Schema(title = "图片名称")
    private String name;

    @Schema(title = "文件标识")
    private String sha1;

    @Schema(title = "绝对地址")
    private String url;

    @Schema(title = "存储引擎")
    private String type;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}