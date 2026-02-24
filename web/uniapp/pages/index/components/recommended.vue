<template>
  <view class="recommended-section" style="margin-top: 20rpx;">
    <view class="section-header">
      <text class="section-title">为你推荐</text>
      <view class="more-btn" @click="handleMoreClick">
        <text>更多</text><uni-icons type="right" size="14"></uni-icons>
      </view>
    </view>
    <scroll-view class="recommended-scroll" scroll-x>
      <view class="recommended-scroll-content">
        <view
          v-for="product in products"
          :key="product.id"
          class="recommended-card"
          @click="handleProductClick(product)"
        >
          <image :src="product.imageUrl" :alt="product.name" class="recommended-image" />
          <view class="recommended-info">
            <text class="recommended-name">{{ product.name }}</text>
            <text class="recommended-price">¥{{ product.price }}</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
export default {
  name: 'RecommendedSection',
  props: {
    products: {
      type: Array,
      default: () => []
    }
  },
  methods: {
    // 处理商品点击
    handleProductClick(product) {
      this.$emit('product-click', product);
    },
    // 处理更多点击
    handleMoreClick() {
      this.$emit('more-click');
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

/* 为你推荐 */
.recommended-section {
  padding: 16px;
  background-color: #fff;
  border-radius: 8px;
}

.dark-theme .recommended-section {
  background-color: #2a2a2a;
}

.recommended-scroll {
  overflow-x: auto;
  padding-bottom: 8px;
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.recommended-scroll::-webkit-scrollbar {
  display: none; /* Chrome, Safari, Opera */
}

.recommended-scroll-content {
  display: flex;
  gap: 12px;
  width: max-content;
  
  /* 确保内容正确包裹 */
  overflow: hidden;
}

.recommended-card {
  width: 120px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.dark-theme .recommended-card {
  background-color: #333;
}

.recommended-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
}

.recommended-info {
  padding: 8px;
}

.recommended-name {
  font-size: 12px;
  font-weight: bold;
  margin-bottom: 4px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dark-theme .recommended-name {
  color: #fff;
}

.recommended-price {
  font-size: 14px;
  font-weight: bold;
  color: #e93939;
  margin-bottom: 4px;
}
</style>