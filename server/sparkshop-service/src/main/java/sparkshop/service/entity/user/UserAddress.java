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
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户地址表实体")
@TableName("sp_user_address")
public class UserAddress implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(title = "用户地址id")
    private Integer id;

    @Schema(title = "用户id")
    private Integer userId;

    @Schema(title = "收货人姓名")
    private String realName;

    @Schema(title = "收货人电话")
    private String phone;

    @Schema(title = "收货人所在省")
    private String province;

    @Schema(title = "收货人所在市")
    private String city;

    @Schema(title = "收货人所在区")
    private String county;

    @Schema(title = "收货人详细地址")
    private String detail;

    @Schema(title = "邮编")
    private Integer postCode;

    @Schema(title = "经度")
    private String longitude;

    @Schema(title = "纬度")
    private String latitude;

    @Schema(title = "是否默认 1:是 2:否")
    private Integer isDefault;

    @Schema(title = "是否删除 1:正常 2:删除")
    private Integer isDel;

    @Schema(title = "添加时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;
}