// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.coupon;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.front.coupon.*;

import java.util.List;

public interface IFrontCouponService {
    
    /**
     * 获取商品可领取的优惠券列表
     * @param goodsId 商品ID
     * @return 优惠券列表
     */
    List<GoodsCouponResponseVo> getCanReceiveList(Integer goodsId);
    
    /**
     * 获取我的可用优惠券
     * @param requestVo 请求参数
     * @return 可用优惠券列表
     */
    List<MyValidCouponResponseVo> getMyValidCoupon(MyValidCouponRequestVo requestVo);
    
    /**
     * 用户领取优惠券
     * @param couponId 优惠券ID
     */
    void receive(Integer couponId);
    
    /**
     * 获取全部可领取的优惠券列表
     * @param requestVo 请求参数
     * @return 优惠券列表响应
     */
    PageResult<GoodsCouponResponseVo> getCouponList(CouponListRequestVo requestVo);
    
    /**
     * 获取我的优惠券列表
     * @param requestVo 请求参数
     * @return 我的优惠券分页响应
     */
    PageResult<MyCouponListResponseVo> getMyCouponList(MyCouponListRequestVo requestVo);
}