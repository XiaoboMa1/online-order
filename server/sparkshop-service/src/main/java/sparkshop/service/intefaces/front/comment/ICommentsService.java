// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.comment;

import sparkshop.service.vo.front.comment.CommentQueryVo;
import sparkshop.service.vo.front.comment.CommentResponseVo;

public interface ICommentsService {
    
    /**
     * 获取商品评论
     * @param queryVo 查询参数
     * @return CommentResponseVo
     */
    CommentResponseVo getComments(CommentQueryVo queryVo);
}