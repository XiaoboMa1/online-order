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
@Schema(title = "存储引擎vo")
@Builder
public class StoreConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "阿里云配置")
    private Map<String, String> aliyun;

    @Schema(title = "腾讯云配置")
    private Map<String, String> qcloud;

    @Schema(title = "七牛云配置")
    private Map<String, String> qiniu;

    @Schema(title = "本地配置")
    private Map<String, String> store;
}
