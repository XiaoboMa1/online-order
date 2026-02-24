// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( https://opensource.org/licenses/mit-license.php )
// +----------------------------------------------------------------------
// | Author: NickBai
// +----------------------------------------------------------------------

import request from "@/utils/request.js";

export default {
	// 获取可领取的优惠券列表
	canReceiveList: {
		get: async function(data = {}) {
			return await request.get('coupon/getCanReceiveList', data);
		}
	},
	// 获取我的优惠券
	validCoupon: {
		post: async function(data = {}) {
			return await request.post('coupon/getMyValidCoupon', data);
		}
	},
	// 领取优惠券
	receive: {
		post: async function(data = {}) {
			return await request.post('coupon/receive', data);
		}
	},
	// 我的优惠券
	myCouponList: {
		get: async function(data = {}) {
			return await request.get('coupon/myCouponList', data);
		}
	},
	// 全部的优惠券
	couponList: {
		get: async function(data = {}) {
			return await request.get('coupon/list', data);
		}
	}
}