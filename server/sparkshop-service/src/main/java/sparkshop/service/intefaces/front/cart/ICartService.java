// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.cart;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.common.ComQueryVo;
import sparkshop.service.vo.front.cart.AddCartRequestVo;
import sparkshop.service.vo.front.cart.AddCartResponseVo;
import sparkshop.service.vo.front.cart.CartListResponseVo;

public interface ICartService {

    /**
     * 获取购物车数量
     * @return Long
     */
    Long getCartNum();

    /**
     * 添加购物车
     * @param requestVo 添加购物车请求参数
     * @return 添加购物车响应参数
     */
    AddCartResponseVo addCart(AddCartRequestVo requestVo);

    /**
     * 获取购物车列表
     * @param queryVo ComQueryVo
     * @return 购物车列表响应参数
     */
    PageResult<CartListResponseVo.CartItemVo> getCartList(ComQueryVo queryVo);
}
