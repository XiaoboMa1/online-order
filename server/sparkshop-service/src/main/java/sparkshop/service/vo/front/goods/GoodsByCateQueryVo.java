// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.goods;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "分类商品查询参数")
public class GoodsByCateQueryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "分类ID")
    private Integer cateId;

    @Schema(title = "每页条数")
    private Integer limit;

    @Schema(title = "当前页码")
    private Integer page;

    @Schema(title = "按销量排序 0:否 1:是")
    private Integer orderBySales;

    @Schema(title = "按价格排序 0:否 1:升序 2:降序")
    private Integer orderByPrice;
}