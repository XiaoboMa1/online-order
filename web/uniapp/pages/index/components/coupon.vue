<template>
  <view 
	class="coupon-section" 
	:style="{
		'background': item.bgColor, 
		'border-radius': item.bgStyle == 'circle' ? '10px' : '0px', 
		'margin': '0px ' + item.bgMargin + 'px', 
		'margin-top': item.pageMargin + 'px'}"
	>
    <view class="section-header">
      <text class="section-title">优惠券中心</text>
      <view class="more-btn" @click="handleMoreCoupons">
        <text>更多</text><uni-icons type="right" size="14" color="#999"></uni-icons>
      </view>
    </view>
    
    <view class="coupon-list">
      <view
        v-for="coupon in coupons"
        :key="coupon.id"
        class="coupon-item"
        :class="{ 'discount': coupon.type === 'discount' }"
        @click="handleCouponClick(coupon)"
      >
        <view class="coupon-left">
          <view class="coupon-amount" v-if="coupon.type == 1">
            <text class="currency">¥</text>
            <text class="amount">{{ coupon.amount }}</text>
          </view>
          <view class="coupon-amount" v-else-if="coupon.type == 2">
            <text class="amount">{{ coupon.discount * 100 }}</text>
            <text class="currency">折</text>
          </view>
          <text class="coupon-condition" v-if="coupon.isThreshold == 1">
			  <text v-if="coupon.type == 1">满{{ coupon.thresholdAmount }}减{{ coupon.amount }}元</text>
			  <text v-else>满{{ coupon.thresholdAmount }}打{{ coupon.discount * 100 }}折</text>
		  </text>
		  <text class="coupon-condition" v-else>无门槛</text>
        </view>
        <view class="coupon-divider"></view>
        <view class="coupon-right">
          <text class="coupon-title">{{ coupon.name }}</text>
          <text class="coupon-date" v-if="coupon.validityType == 1">有效期至: {{ coupon.endTime.replace("T00:00:00", " ") }}</text>
		  <text class="coupon-date" v-else>有效期至: 领取后 {{ coupon.receiveUsefulDay }}天</text>
          <text class="coupon-btn" :class="{ 'coupon-used': coupon.isReceived == 1 }">
            {{ coupon.isReceived == 1 ? '已领取' : '立即领取' }}
          </text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'CouponSection',
  props: {
	item: {
	  type: Object,
	  default: {}
	}
  },
  data() {
	  return {
		  coupons: []
	  }
  },
  mounted() {
  	this.getCouponList()
  },
  methods: {
    // 获取优惠券
	async getCouponList() {
		let res = await this.$api.home.getCouponList.get()
		this.coupons = res.data
	},
	// 领取优惠券
	async handleCouponClick(row) {
		let res = await this.$api.coupon.receive.post({id: row.id})
		if (res.code == 0) {
			this.$tool.msg(res.msg)
			this.getCouponList()
		} else {
			this.$tool.msg(res.msg)
		}
	},
	// 跳转到领券中心
	handleMoreCoupons() {
		uni.navigateTo({
			url: '/pages/coupon/center'
		})
	}
  }
}
</script>

<style scoped lang="scss">
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 12px;
  color: #333;
  padding-top: 20rpx;
}

.dark-theme .section-title {
  color: #fff;
}

.more-btn {
  color: #999;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

/* 优惠券区域样式 */
.coupon-section {
  padding: 5px 16PX 10px;
  background-color: #fff;
  border-radius: 8px;
}

.dark-theme .coupon-section {
  background-color: #2a2a2a;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  
  /* 确保内容正确包裹 */
  overflow: hidden;
}

.coupon-item {
  display: flex;
  background: linear-gradient(135deg, #fff5f5, #fff);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s ease;
  height: 90px;
  
  /* 确保内容正确包裹 */
  flex-shrink: 0;
}

.dark-theme .coupon-item {
  background: linear-gradient(135deg, #2a1a1a, #2a2a2a);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.coupon-left {
  flex: 0 0 120px;
  background-color: #e93939;
  color: #fff;
  padding: 15px 10px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
}

.coupon-amount {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin-bottom: 4px;
}

.currency {
  font-size: 16px;
  font-weight: normal;
}

.amount {
  font-size: 24px;
  font-weight: bold;
  line-height: 1;
}

.coupon-condition {
  font-size: 14px;
  opacity: 0.9;
  text-align: center;
}

.coupon-divider {
  width: 1px;
  background-image: repeating-linear-gradient(
    to bottom,
    #ddd 0,
    #ddd 4px,
    transparent 4px,
    transparent 8px
  );
  margin: 0 8px;
}

.dark-theme .coupon-divider {
  background-image: repeating-linear-gradient(
    to bottom,
    #555 0,
    #555 4px,
    transparent 4px,
    transparent 8px
  );
}

.coupon-right {
  flex: 1;
  padding: 5px 10px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  align-items: flex-start;
}

.coupon-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.dark-theme .coupon-title {
  color: #fff;
}

.coupon-date {
  font-size: 12px;
  color: #999;
}

.dark-theme .coupon-date {
  color: #aaa;
}

.coupon-btn {
  padding: 4px 8px;
  background: linear-gradient(90deg, #e93323 0%, #FF7931 100%);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
  transition: all 0.3s ease;
  white-space: nowrap;
  align-self: flex-end;
  margin-top: auto;
  margin-bottom: 5px;
}

.coupon-btn:hover {
  background-color: #d63031;
}

.coupon-used {
  background: #ccc !important;
  color: #999 !important;
}
</style>