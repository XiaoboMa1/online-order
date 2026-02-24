// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.admin.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商品管理vo")
public class GoodsQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "分类id")
    private Integer cateId;

    @Schema(title = "商品状态类型")
    private Integer tabType;

    @Schema(title = "商品类型")
    private Integer type;
    
    @Schema(title = "商品名称")
    private String name;

    @Schema(title = "分页")
    private long page;

    @Schema(title = "每页大小")
    private long limit;
}
