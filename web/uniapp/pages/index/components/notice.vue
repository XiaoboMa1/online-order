<template>
  <view 
	class="announcement" 
	:style="{
		'background': item.bgColor, 
		'border-radius': item.bgStyle == 'circle' ? '6px' : '0px', 
		'margin-top': item.pageMargin + 'px', 
		'margin-left': item.bgMargin + 'px', 
		'margin-right': item.bgMargin + 'px'}"
	>
    <swiper
      class="announcement-swiper"
      :vertical="item.slider == 1"
      :autoplay="true"
      :interval="3000"
      :duration="500"
      circular
      :display-multiple-items="1"
    >
      <swiper-item v-for="(notice, nIndex) in item.content" :key='nIndex' class="swiper-item">
        <view class="announcement-content" @click="navTo(notice.link)">
          <image :src="domain + `/home/laba.png`" class="announcement-icon"></image>
          <text class="announcement-text">{{ notice.title }}</text>
        </view>
      </swiper-item>
    </swiper>
  </view>
</template>

<script>
	import {
		BASE_URL
	} from '@/config/app';
	export default {
	  name: 'Notice',
	  props: {
		item: {
		  type: Object,
		  default: {}
		},
		menuMap: {
			type: Array,
			default() {
				return []
			}
		},
	  },
	  data() {
	   return {
	    domain: BASE_URL
	   }
	  },
	  created() {
	   // 确保只有一个公告时不会自动轮播
	   if (this.item.content && this.item.content.length <= 1) {
	    this.autoplay = false;
	   }
	  },
	  methods: {
		navTo(url) {
			if (this.menuMap.indexOf(url) != -1) {
				uni.switchTab({
					url
				})
			} else {
				uni.navigateTo({
					url
				})
			}
		}
	  }
	}
</script>

<style scoped lang="scss">
.announcement {
  margin-top: 8px;
  padding: 10px 16px;
  background-color: rgba(255, 255, 255, 0.9); /* 半透明白色背景 */
  border-radius: 8px;
  display: flex;
  align-items: center;
  backdrop-filter: blur(5px); /* 添加毛玻璃效果 */
}

.dark-theme .announcement {
  background-color: #2a2a2a;
}

.announcement-swiper {
  height: 60rpx;
  width: 100%;
}

.swiper-item {
  display: flex;
  align-items: center;
}

.announcement-content {
  display: flex;
  align-items: center;
  width: 100%;
}

.announcement-icon {
  width: 40rpx;
  height: 40rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.announcement-text {
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

.dark-theme .announcement-text {
  color: #ccc;
}
</style>