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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.service.validate.admin.goods.GoodsAttrTplValidate;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(title = "商品参数vo")
public class GoodsAttrTplVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    @Schema(title = "参数id")
    private Integer id;

    @Schema(title = "参数名")
    private String name;

    @Schema(title = "参数配置")
    private String value;

    @Schema(title = "参数配置")
    private GoodsAttrTplValidate attr;
}