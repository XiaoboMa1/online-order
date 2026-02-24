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
@Schema(title = "用户访问表实体")
public class UserPv implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "id")
    private Integer id;

    @Schema(title = "访问ip")
    private String ip;
    
    @Schema(title = "用户访问头")
    private String userAgent;

    @Schema(title = "访问者")
    private Integer userId;

    @Schema(title = "访问者名")
    private String userName;

    @Schema(title = "是否是游客 1:是 2:否")
    private Integer visitor;
    
    @Schema(title = "访问时间")
    private LocalDateTime createTime;

    @Schema(title = "更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private BigDecimal totalPv;

    @TableField(exist = false)
    private BigDecimal totalDataNum;
}