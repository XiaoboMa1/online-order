// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.setting;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "地址表实体")
public class SetCity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "父级")
    private Integer pid;

    @Schema(title = "名称")
    private String name;

    @Schema(title = "简称")
    private String shortname;

    @Schema(title = "经度")
    private String longitude;

    @Schema(title = "纬度")
    private String latitude;

    @Schema(title = "级别")
    private Integer level;

    @Schema(title = "排序")
    private Integer sort;

    @Schema(title = "状态1有效")
    private Integer isShow;
}