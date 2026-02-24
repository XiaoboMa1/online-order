// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "系统管理员实体")
public class AdminUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type=IdType.AUTO)
    @Schema(title = "ID")
    private Integer id;

    @Schema(title = "用户账号")
    private String name;

    @Schema(title = "用户昵称")
    private String nickname;

    @Schema(title = "用户密码")
    private String password;

    @Schema(title = "加密盐")
    private String salt;

    @Schema(title = "用户头像")
    private String avatar;

    @Schema(title = "角色id")
    private Integer roleId;

    @Schema(title = "最近一次登录ip")
    private String lastLoginIp;

    @Schema(title = "最后登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime LastLoginTime;

    @Schema(title = "最后一次登录agent")
    private String lastLoginAgent;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
