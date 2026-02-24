// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户表实体")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(title = "ID")
    private Integer id;

    @Schema(title = "上级分销员ID")
    private Integer parentSpreadId;

    @Schema(title = "编码")
    private String code;

    @Schema(title = "所属分组")
    private Integer groupId;

    @Schema(title = "来源")
    private Integer sourceId;

    @Schema(title = "openid")
    private String openId;

    @Schema(title = "昵称")
    private String nickname;

    @Schema(title = "头像")
    private String avatar;

    @Schema(title = "邮箱")
    private String email;

    @Schema(title = "性别")
    private Integer sex;

    @Schema(title = "真实姓名")
    private String realName;

    @Schema(title = "密码")
    private String password;

    @Schema(title = "手机号")
    private String phone;

    @Schema(title = "生日")
    private String birthday;

    @Schema(title = "身份证号")
    private String idCard;

    @Schema(title = "地址")
    private String address;

    @Schema(title = "经验")
    private Integer experience;

    @Schema(title = "vip等级")
    private Integer vipLevel;

    @Schema(title = "余额")
    private BigDecimal balance;

    @Schema(title = "积分")
    private Integer integral;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "注册时间")
    private LocalDateTime registerTime;

    @Schema(title = "是否分销员")
    private Integer isAgent;

    @Schema(title = "分销员绑定时间")
    private LocalDateTime agentBindTime;

    @Schema(title = "最后一次访问时间")
    private LocalDateTime lastVisitTime;

    @Schema(title = "创建时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private BigDecimal totalRegNum;

    @TableField(exist = false)
    private String day;

    @Schema(title = "推广用户数")
    @TableField(exist = false)
    private long agentUserNum;
}