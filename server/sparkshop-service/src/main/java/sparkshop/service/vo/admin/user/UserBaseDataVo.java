// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Schema(title = "用户基础信息vo")
public class UserBaseDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "用户分组数据")
    private List<UserGroupDataVo> group;

    @Schema(title = "用户等级数据")
    private List<UserLevelDataVo> level;

    @Schema(title = "用户标签数据")
    private List<UserLabelDataVo> label;

    @Schema(title = "用户来源")
    private Map<Integer, String> source;
}
