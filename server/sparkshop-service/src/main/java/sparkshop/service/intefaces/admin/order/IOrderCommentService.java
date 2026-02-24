// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.order;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.admin.order.CommentQueryVo;
import sparkshop.service.vo.admin.order.OrderCommentVo;

public interface IOrderCommentService {

    /**
     * 订单评价列表
     * @param queryVo CommentQueryVo
     * @return PageResult<OrderCommentVo>
     */
    PageResult<OrderCommentVo> getOrderComments(CommentQueryVo queryVo);

    /**
     * 商品评价
     * @param id Integer
     */
    void delOrderComment(Integer id);
}
