// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.website;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(title = "端幻灯管理Vo")
public class WebsiteSliderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "轮播id")
    private Integer id;

    @Schema(title = "轮播描述")
    private String name;

    @Schema(title = "位置 1:小程序  2:pc")
    private Integer position;

    @Schema(title = "链接方式 1:指向商品 2:自定义")
    private Integer type;

    @Schema(title = "链接地址")
    @JsonProperty("target_url")
    private String targetUrl;

    @Schema(title = "图片地址")
    @JsonProperty("pic_url")
    private String picUrl;

    @Schema(title = "排序值")
    private Integer sort;

    @Schema(title = "创建时间")
    @JsonProperty("create_time")
    private LocalDateTime createTime;
}