// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.system;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
@Schema(title = "支付配置Vo")
@Builder
public class PayConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "支付宝配置")
    private Map<String, String> alipay;

    @Schema(title = "余额配置")
    private Map<String, String> balance;

    @Schema(title = "微信配置")
    private Map<String, String> wechat;
}