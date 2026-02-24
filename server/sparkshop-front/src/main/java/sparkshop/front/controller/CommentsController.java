// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.comment.ICommentsService;
import sparkshop.service.vo.front.comment.CommentQueryVo;
import sparkshop.service.vo.front.comment.CommentResponseVo;

@RestController
@RequestMapping("api/comments")
@Tag(name = "评价接口")
public class CommentsController {

    @Autowired
    private ICommentsService commentsService;

    @GetMapping("/getComments")
    @Operation(summary = "获取商品评论")
    public AjaxResult<CommentResponseVo> getComments(CommentQueryVo queryVo) {

        return AjaxResult.success(commentsService.getComments(queryVo));
    }
}
