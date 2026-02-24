<template>
  <view class="ad-banner" @click="handleAdClick">
    <image :src="imageUrl" alt="广告" class="ad-image" mode="widthFix"/>
  </view>
</template>

<script>
export default {
  name: 'AdBanner',
  props: {
    imageUrl: {
      type: String,
      default: ''
    },
  },
  methods: {
    // 处理广告点击
    handleAdClick() {
      this.$emit('click');
    }
  }
}
</script>

<style scoped lang="scss">
.ad-banner {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  
  /* 确保内容正确包裹 */
  display: flex;
  flex-direction: column;
}

.ad-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
}
</style>