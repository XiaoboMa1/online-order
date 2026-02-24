<template>
  <view class="coupon-center">

    <!-- 优惠券分类标签 -->
    <view class="tab-container">
      <view 
        v-for="(tab, index) in tabList" 
        :key="index" 
        class="tab-item" 
        :class="{ active: searchForm.status === tab.type }"
        @click="switchTab(tab.type)"
      >
        {{ tab.name }}
      </view>
    </view>
    
    <!-- 优惠券列表 -->
    <scroll-view 
      class="coupon-scroll" 
      scroll-y 
    >
      <view class="coupon-list">
        <view 
          v-for="(coupon, index) in couponList" 
          :key="index" 
          class="coupon-item"
          @click="receiveCoupon(coupon)"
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
            <text class="coupon-date">有效期至: {{ coupon.endTime.replace("T00:00:00", "") }}</text>
			<text class="coupon-date" v-if="coupon.status == 3">使用日期: {{ coupon.usedTime.replace("T00:00:00", "") }}</text>
			<text class="coupon-btn" v-if="coupon.status == 1">
			  去使用
			</text>
            <text class="coupon-btn coupon-received" v-else>
              {{ coupon.status == 2 ? '已使用' : '已过期' }}
            </text>
          </view>
        </view>
        
        <!-- 空状态 -->
        <view class="empty-state" v-if="couponList.length === 0">
          <image src="/static/noSearch.png" mode="aspectFit" class="empty-image"></image>
        </view>
		
		<!-- 加载更多提示 -->
		<view class="loading-more" v-if="!hasMore">
		  <text>没有更多了</text>
		</view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { checkLogin } from '@/libs/login';

export default {
  data() {
    return {
      // 标签列表
      tabList: [
        { name: '未使用', type: 1 },
        { name: '已使用/过期', type: 2 }
      ],
      // 优惠券列表
      couponList: [],
      // 分页参数
	  searchForm: {
		status: 1,
		page: 1,
		limit: 10,
	  },
	  totalPage: 0,
	  hasMore: true
    }
  },
  onLoad() {
    // 检查登录状态
    if (!checkLogin()) {
      return;
    }
    //this.loadCouponList();
  },
  onShow() {
    // 检查登录状态
    if (!checkLogin()) {
      return;
    }
    // 只有在登录状态下才加载优惠券列表
    this.loadCouponList();
  },
  onReachBottom() {
	if (this.searchForm.page < this.totalPage) {
		this.searchForm.page += 1
		this.loadCouponList('more')
	} else {
		this.hasMore = false
	}
   },
  methods: {
    // 切换标签
    switchTab(index) {
      if (this.searchForm.type === index) return;
      this.searchForm.status = index;
      this.searchForm.page = 1;
      this.couponList = [];
      this.loadCouponList();
    },
    
    // 加载优惠券列表
    async loadCouponList(type) {
	  let res = await this.$api.coupon.myCouponList.get(this.searchForm)
	  if (res.code == 0) {
		  if (type == 'more') {
		  	this.couponList = this.couponList.concat(res.data.data)
		  } else {
		  	this.couponList = res.data.data
		  	this.totalPage = res.data.totalPage
			if (this.totalPage == 1) {
				this.hasMore = false
			}
		  }
	  }
    },
    // 去使用
    async gotoUse(row) {
		uni.switchTab({
			url: '/pages/category/category'
		})
    }
  }
}
</script>

<style lang="scss" scoped>

.coupon-center {
  min-height: 100vh;
  background-color: $page-color-base;
  display: flex;
  flex-direction: column;
}

.nav-content {
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.nav-title {
  font-size: $font-lg;
  font-weight: bold;
  color: $font-color-dark;
}

/* 标签容器 */
.tab-container {
  display: flex;
  padding: 0 20rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  font-size: $font-base;
  color: $font-color-base;
  position: relative;
  
  &.active {
    color: $base-color;
    font-weight: bold;
    
    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60rpx;
      height: 4rpx;
      background-color: $base-color;
      border-radius: 2rpx;
    }
  }
}

/* 优惠券滚动区域 */
.coupon-scroll {
  flex: 1;
  height: calc(100vh - 44px - 44px - 80rpx); /* 减去状态栏、导航栏和标签栏高度 */
}

.coupon-list {
  padding: 20rpx;
}

/* 优惠券项 */
.coupon-item {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  overflow: hidden;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.coupon-left {
  flex: 0 0 240rpx;
  background-color: $base-color;
  color: #fff;
  padding: 30rpx 20rpx;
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
  margin-bottom: 10rpx;
}

.currency {
  font-size: $font-base;
  font-weight: normal;
}

.amount {
  font-size: 48rpx;
  font-weight: bold;
  line-height: 1;
}

.coupon-condition {
  font-size: $font-sm;
  opacity: 0.9;
  text-align: center;
}

.coupon-divider {
  width: 2rpx;
  background-image: repeating-linear-gradient(
    to bottom,
    #eee 0,
    #eee 8rpx,
    transparent 8rpx,
    transparent 16rpx
  );
  margin: 0 16rpx;
}

.coupon-right {
  flex: 1;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.coupon-title {
  font-size: $font-lg;
  color: $font-color-dark;
  margin-bottom: 10rpx;
  font-weight: bold;
}

.coupon-date {
  font-size: $font-sm;
  color: $font-color-light;
}

.coupon-btn {
  align-self: flex-end;
  padding: 10rpx 24rpx;
  background: linear-gradient(90deg, $base-color 0%, #FF7931 100%);
  color: #fff;
  border-radius: 24rpx;
  font-size: $font-sm;
  font-weight: bold;
  transition: all 0.3s ease;
}

.coupon-received {
  background: #ccc !important;
  color: #999 !important;
}

/* 加载更多提示 */
.loading-more {
  text-align: center;
  padding: 20rpx 0;
  color: $font-color-light;
  font-size: $font-sm;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-image {
  margin-bottom: 20rpx;
}

.empty-text {
  color: $font-color-light;
  font-size: $font-base;
}
</style>