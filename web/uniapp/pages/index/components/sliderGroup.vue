<template>
  <view 
	class="quick-links"
	:style="{
		'margin-left': links.borderMargin + 'px', 
		'margin-right': links.borderMargin + 'px', 
		'margin-top': links.pageMargin + 'px', 
		'background': links.bgColor}"
	>
    <view
      v-for="(item, index) in links.content"
      :key="index"
      class="quick-link-item"
      @click="handleQuickLinkClick(item)"
    >
      <image :src="item.icon" style="width: 45px;height: 45px;"></image>
      <text class="quick-link-label">{{ item.title }}</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'sliderGroup',
  props: {
    links: {
      type: Object,
      default: {}
    }
  },
  methods: {
    // 处理快捷链接点击
    handleQuickLinkClick(link) {
		uni.navigateTo({
			url: link.link
		})
    }
  }
}
</script>

<style scoped lang="scss">
.quick-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 8px;
  padding: 16px;
  background-color: rgba(255, 255, 255, 0.9); /* 半透明白色背景 */
  border-radius: 8px;
  backdrop-filter: blur(5px); /* 添加毛玻璃效果 */
  
  /* 确保内容正确包裹 */
  overflow: hidden;
}

.dark-theme .quick-links {
  background-color: #2a2a2a;
}

.quick-link-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.quick-link-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 8px;
}

.bg-red-500 { background-color: #ef4444; }
.bg-blue-500 { background-color: #3b82f6; }
.bg-yellow-500 { background-color: #eab308; }
.bg-green-500 { background-color: #22c55e; }
.bg-purple-500 { background-color: #a855f7; }
.bg-gray-500 { background-color: #6b7280; }
.bg-pink-500 { background-color: #ec4899; }
.bg-orange-500 { background-color: #f97316; }

.quick-link-label {
  font-size: 12px;
  color: #333;
  margin-top: 8rpx;
}

.dark-theme .quick-link-label {
  color: #ccc;
}
</style>