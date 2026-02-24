// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.coupon;

import sparkshop.common.core.PageResult;
import sparkshop.service.validate.admin.coupon.CouponAddValidate;
import sparkshop.service.vo.admin.coupon.*;
import sparkshop.service.vo.admin.goods.GoodsCouponVo;

import java.util.List;

public interface ICouponService {

    /**
     * 获取优惠券列表
     * @param queryVo CouponQueryVo
     * @return PageResult<CouponVo>
     */
    PageResult<CouponVo> getCouponList(CouponQueryVo queryVo);

    /**
     * 添加优惠券
     * @param validate CouponAddValidate
     */
    void addCoupon(CouponAddValidate validate);

    /**
     * 获取优惠券关联的商品
     * @param id Integer
     * @return List<CouponGoodsVo>
     */
    List<CouponGoodsVo> getCouponGoods(Integer id);

    /**
     * 获取某个优惠券领取记录
     * @param queryVo CouponLogQueryVo
     * @return PageResult<CouponReceiveLogVo>
     */
    PageResult<CouponReceiveLogVo> getCouponReceiveLog(CouponLogQueryVo queryVo);

    /**
     * 获取所有的优惠券领取记录
     * @param queryVo CouponReceiveLogQueryVo
     * @return PageResult<CouponReceiveLogVo>
     */
    PageResult<CouponReceiveLogVo> getReceiveLogs(CouponReceiveLogQueryVo queryVo);

    /**
     * 优惠券详情
     * @param id Integer
     * @return List<GoodsCouponVo>
     */
    List<GoodsCouponVo> getCouponDetail(Integer id);

    /**
     * 作废优惠券
     * @param id Integer
     */
    void closeCoupon(Integer id);

    /**
     * 返还订单消耗的优惠券
     * @param orderId Integer
     */
    void returnCoupon(Integer orderId);
}
