package sparkshop.service.vo.admin.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "用户订单收件地址实体")
public class OrderAddressVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "地址id")
    private Integer id;

    @Schema(title = "订单id")
    @JsonProperty("order_id")
    private Integer orderId;

    @Schema(title = "下单人id")
    @JsonProperty("user_id")
    private Integer userId;

    @Schema(title = "管理的地址id")
    @JsonProperty("address_id")
    private Integer addressId;

    @Schema(title = "收货人")
    @JsonProperty("user_name")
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
    @JsonProperty("post_code")
    private Integer postCode;

    @Schema(title = "经度")
    private String longitude;

    @Schema(title = "纬度")
    private String latitude;

    @Schema(title = "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;
}