<template>
  <view 
	class="seckill-section" 
	:style="{
		'background': item.bgColor, 
		'border-radius': item.bgStyle == 'circle' ? '10px' : '0px', 
		'margin': '0px ' + item.bgMargin + 'px', 
		'margin-top': item.pageMargin + 'px'}"
	>
    <view class="seckill-header">
      <view class="seckill-title">
        <image :src="domain + `/home/seckill.png`" class="seckill-icon"></image>
        <text>限时秒杀</text>
        <view class="seckill-timer">
          <text class="time-block">{{ formattedTime.hours }}</text>
          <text class="time-separator">:</text>
          <text class="time-block">{{ formattedTime.minutes }}</text>
          <text class="time-separator">:</text>
          <text class="time-block">{{ formattedTime.seconds }}</text>
        </view>
      </view>
      <view class="seckill-more" @click="handleMoreClick">
        <text>更多</text><uni-icons type="right" size="14" color="#999"></uni-icons>
      </view>
    </view>
    
    <scroll-view class="seckill-products" scroll-x="true" :show-scrollbar="false">
      <view class="seckill-products-container">
        <view
          v-for="product in products"
          :key="product.id"
          class="seckill-product"
          @click="handleProductClick(product)"
        >
          <image :src="product.pic" :alt="product.name" class="seckill-product-image" />
          <view class="seckill-product-info">
            <text class="seckill-product-name">{{ product.name }}</text>
            <view class="seckill-product-price">
              <view class="seckill-current-price">
                <text class="price-symbol">¥</text>
                <text class="price-number">{{ product.seckillPrice }}</text>
              </view>
            </view>
            <view class="seckill-product-discount">
              <text class="seckill-original-price">¥{{ product.originalPrice }}</text>
              <text class="seckill-discount" v-if="getDiscount(product.seckillPrice, product.originalPrice) !== 100">{{ getDiscount(product.seckillPrice, product.originalPrice) }}折</text>
            </view>
            <view class="seckill-progress">
              <view class="seckill-progress-bar" :style="{width: getProgress(product) + '%'}"></view>
            </view>
            <text class="seckill-progress-text">已抢{{ getProgress(product) }}%</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { BASE_URL } from '@/config/app';

export default {
  name: 'SeckillSection',
  props: {
    timer: {
      type: Object,
      default: () => ({
        hours: '02',
        minutes: '15',
        seconds: '30'
      })
    },
	item: {
		type: Object,
		default: {}
	}
  },
  data() {
   return {
  domain: BASE_URL,
  products: [],
  leftSeconds: 0,
  countdownTimer: null
   }
  },
  computed: {
    // 根据leftSeconds计算时分秒
    formattedTime() {
      const hours = Math.floor(this.leftSeconds / 3600);
      const minutes = Math.floor((this.leftSeconds % 3600) / 60);
      const seconds = this.leftSeconds % 60;
      
      return {
        hours: hours.toString().padStart(2, '0'),
        minutes: minutes.toString().padStart(2, '0'),
        seconds: seconds.toString().padStart(2, '0')
      };
    }
  },
  mounted() {
  	this.getSeckillList()
  },
  beforeDestroy() {
    // 组件销毁前清除定时器
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
    }
  },
  methods: {
    async getSeckillList() {
   let res = await this.$api.home.getSeckillList.get()
   this.products = res.data.list
   this.leftSeconds = res.data.leftSeconds
   // 启动倒计时
   this.startCountdown()
 },
    // 启动倒计时
    startCountdown() {
      // 清除可能存在的旧定时器
      if (this.countdownTimer) {
        clearInterval(this.countdownTimer);
      }
      
      // 设置新的定时器，每秒更新一次
      this.countdownTimer = setInterval(() => {
        if (this.leftSeconds > 0) {
          this.leftSeconds--;
        } else {
          // 倒计时结束，清除定时器
          clearInterval(this.countdownTimer);
          this.countdownTimer = null;
        }
      }, 1000);
    },
    // 计算折扣
    getDiscount(seckillPrice, originalPrice) {
      if (!seckillPrice || !originalPrice || originalPrice === 0) return 100;
      const discount = (seckillPrice / originalPrice) * 100;
      // 如果折扣为100，返回100（用于条件判断）
      if (Math.round(discount) === 100) return 100;
      // 返回整数形式的折扣值，如0.96返回96
      return Math.round(discount);
    },
    // 计算进度百分比
    getProgress(product) {
      const sales = Number(product.sales) || 0;
      const stock = Number(product.stock) || 0;
      const total = stock + sales;
      
      if (total === 0) return 0;
      
      const percentage = (sales / total) * 100;
      return Math.round(percentage);
    },
	handleMoreClick() {
		uni.navigateTo({
			url: '/pages/seckill/index'
		})
	},
	handleProductClick(row) {
		uni.navigateTo({
			url: '/pages/seckill/product?id=' + row.id
		})
	}
  }
}
</script>

<style scoped lang="scss">
.seckill-section {
  margin-top: 20rpx;
  padding: 16px;
  background-color: #fff;
  border-radius: 8px;
  font-family: 'PingFang SC', sans-serif;
  font-size: 14px;
}
.seckill-icon {
	width: 50rpx;
	height: 50rpx;
	margin-right: 8rpx;
}
.seckill-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.seckill-title {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.dark-theme .seckill-title {
  color: #fff;
}

.seckill-timer {
  display: flex;
  align-items: center;
  margin-left: 12px;
}

.time-block {
  background: linear-gradient(90deg, #e93323 0%, #FF7931 100%);
  color: #fff;
  padding: 4px 6px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
  margin: 0 2px;
  min-width: 24px;
  text-align: center;
}

.time-separator {
  margin: 0 4px;
  color: #333;
  font-weight: bold;
}

.dark-theme .time-separator {
  color: #fff;
}

.seckill-more {
  font-size: 14px;
  color: #999;
  display: flex;
  align-items: center;
}

.seckill-more i, .seckill-more .uni-icons {
  margin-left: 4px;
}

.seckill-products {
  width: 100%;
  white-space: nowrap;
}

.seckill-products-container {
  display: flex;
  gap: 12px;
  padding-bottom: 8px;
  width: max-content;
}

.seckill-products .seckill-product {
  flex-shrink: 0;
  width: 120px;
  display: inline-block;
}

.seckill-product {
  flex-shrink: 0;
  width: 120px;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.dark-theme .seckill-product {
  background-color: #333;
}

.seckill-product-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
}

.seckill-product-info {
  padding: 8px;
}

.seckill-product-name {
  font-size: 13px;
  color: #333;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%;
  display: block;
}

.dark-theme .seckill-product-name {
  color: #fff;
}

.seckill-product-price {
  margin-bottom: 4px;
}

.seckill-current-price {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 12px;
  font-weight: bold;
  color: #e93939;
  margin-right: 2px;
}

.price-number {
  font-size: 18px;
  font-weight: bold;
  color: #e93939;
}

.seckill-product-discount {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.seckill-original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
  margin-right: 6px;
}

.seckill-discount {
  background-color: #e93939;
  color: #fff;
  font-size: 10px;
  padding: 2px 4px;
  border-radius: 4px;
}

.seckill-progress {
  margin-top: 6px;
  height: 4px;
  background-color: #f5f5f5;
  border-radius: 2px;
  overflow: hidden;
}

.dark-theme .seckill-progress {
  background-color: #444;
}

.seckill-progress-bar {
  height: 100%;
  background-color: #e93939;
  border-radius: 2px;
}

.seckill-progress-text {
  font-size: 10px;
  color: #999;
  margin-top: 4px;
  text-align: right;
}

.dark-theme .seckill-progress-text {
  color: #aaa;
}
</style>