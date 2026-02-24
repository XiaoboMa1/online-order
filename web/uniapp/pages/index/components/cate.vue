<template>
  <view 
	class="category-matrix" 
	:style="{
		'background': item.bgColor, 
		'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 
		'margin-left': item.bgMargin + 'px', 
		'margin-right': item.bgMargin + 'px', 
		'margin-top': item.pageMargin + 'px'}"
	>
    <!-- 标题栏 -->
    <view class="category-header" v-if="item.title">
      <view class="category-title">推荐分类</view>
      <view class="category-more" v-if="item.showMore" @click="handleMoreClick">
        <text>更多</text>
        <text class="iconfont icon-arrow-right"></text>
      </view>
    </view>
    
    <!-- 分类图片矩阵 -->
    <view class="category-grid">
      <view 
        class="category-item"
        v-for="(category, index) in categories"
        :key="index"
        @click="handleCategoryClick(category)"
      >
        <view class="category-image-container">
          <image :src="category.image" class="category-image" mode="aspectFill" />
        </view>
        <text class="category-name">{{ category.name }}</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'CategoryMatrix',
  props: {
    item: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      // 静态分类数据，实际项目中应该从API获取
      categories: [
        { id: 1, name: '手机数码', image: 'https://picsum.photos/seed/category1/100/100.jpg' },
        { id: 2, name: '服装鞋包', image: 'https://picsum.photos/seed/category2/100/100.jpg' },
        { id: 3, name: '家居生活', image: 'https://picsum.photos/seed/category3/100/100.jpg' },
        { id: 4, name: '美妆护肤', image: 'https://picsum.photos/seed/category4/100/100.jpg' },
        { id: 5, name: '食品生鲜', image: 'https://picsum.photos/seed/category5/100/100.jpg' },
        { id: 6, name: '母婴用品', image: 'https://picsum.photos/seed/category6/100/100.jpg' },
        { id: 7, name: '运动户外', image: 'https://picsum.photos/seed/category7/100/100.jpg' },
        { id: 8, name: '图书音像', image: 'https://picsum.photos/seed/category8/100/100.jpg' }
      ]
    }
  },
  methods: {
    // 处理分类点击
    handleCategoryClick(category) {
      this.$emit('category-click', category);
      console.log('点击了分类:', category);
    },
    // 处理更多点击
    handleMoreClick() {
      this.$emit('more-click');
      console.log('点击了更多');
    }
  }
}
</script>

<style scoped lang="scss">
.category-matrix {
  padding: 16px;
  background-color: #fff;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.category-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.category-more {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #999;
  
  .icon-arrow-right {
    margin-left: 4px;
    font-size: 12px;
  }
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -8px;
}

.category-item {
  width: 25%;
  padding: 8px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
}

.category-image-container {
  width: 100%;
  padding-bottom: 100%;
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 8px;
}

.category-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-name {
  font-size: 14px;
  color: #333;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%;
}
</style>