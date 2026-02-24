// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户订单收件地址实体")
public class OrderAddress implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "地址id")
    private Integer id;

    @Schema(title = "订单id")
    private Integer orderId;

    @Schema(title = "下单人id")
    private Integer userId;

    @Schema(title = "管理的地址id")
    private Integer addressId;

    @Schema(title = "收货人")
    private String userName;

    @Schema(title = "手机号")
    private String phone;

    @Schema(title = "收件省份")
    private String province;

    @Schema(title = "收件城市")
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

    @Schema(title = "创建时间")
    private LocalDateTime createTime;
}