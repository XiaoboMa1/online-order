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

@Data
@Schema(title = "用户查询vo")
public class UserQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "用户等级")
    private Integer vipLevel;

    @Schema(title = "所属分组")
    private Integer groupId;

    @Schema(title = "用户标签")
    private String labelId;

    @Schema(title = "手机号码")
    private String phone;

    @Schema(title = "用户昵称")
    private String nickname;

    @Schema(title = "注册开始时间")
    private String registerStartTime;

    @Schema(title = "注册结束时间")
    private String registerEndTime;

    @Schema(title = "上次访问开始时间")
    private String lastVisitStartTime;

    @Schema(title = "上次访问结束时间")
    private String lastVisitEndTime;

    @Schema(title = "来源id")
    private Integer sourceId;

    @Schema(title = "分页")
    private Integer page;

    @Schema(title = "每页大小")
    private Integer limit;
}
