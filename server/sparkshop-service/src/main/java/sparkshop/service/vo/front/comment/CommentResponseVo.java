// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.vo.front.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import sparkshop.common.core.PageResult;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

@Data
@Schema(title = "前端评论响应包装类")
public class CommentResponseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(title = "评论列表")
    private PageResult<CommentVo> list;

    @Schema(title = "评论数量统计")
    private Map<String, Integer> num;
}