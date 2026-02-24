// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.goods;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.order.IOrderCommentService;
import sparkshop.service.vo.admin.order.CommentQueryVo;
import sparkshop.service.vo.admin.order.OrderCommentVo;

@RestController
@RequestMapping("admin/appraise")
@Tag(name = "商品评价")
public class AppraiseController {

    @Autowired
    IOrderCommentService iOrderCommentService;

    @GetMapping("/index")
    @Operation(summary="商品评价列表")
    public AjaxResult<PageResult<OrderCommentVo>> index(CommentQueryVo queryVo) {

        return AjaxResult.success(iOrderCommentService.getOrderComments(queryVo));
    }

    @GetMapping("/del")
    @Operation(summary="商品评价列表")
    public AjaxResult<Object> del(Integer id) {

        iOrderCommentService.delOrderComment(id);
        return AjaxResult.success();
    }
}
