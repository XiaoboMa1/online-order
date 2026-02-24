// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.validate.admin.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import sparkshop.service.validate.admin.goods.GoodsAddValidate;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户添加实体")
public class UserAddValidate implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "用户地址")
    private String address;

    @Schema(title = "头像")
    private GoodsAddValidate.ImageItem avatar;

    @Schema(title = "生日")
    private String birthday;

    @Schema(title = "邮箱")
    private String email;

    @Schema(title = "分组id")
    private Integer groupId;

    @Schema(title = "身份证号")
    private String idCard;

    @Schema(title = "积分")
    private Integer integral;

    @Schema(title = "昵称")
    @NotEmpty(message = "用户昵称不能为空")
    @Length(min = 2, max = 55, message = "用户昵称必须在2~55个字符内")
    private String nickname;

    @Schema(title = "密码")
    private String password;

    @Schema(title = "手机号")
    @NotEmpty(message = "手机号不能为空")
    private String phone;

    @Schema(title = "用户真实姓名")
    private String realName;

    @Schema(title = "注册时间")
    private String registerTime;

    @Schema(title = "来源")
    private Integer sourceId;

    @Schema(title = "状态")
    private Integer status;

    @Schema(title = "用户等级")
    private Integer vipLevel;
}
