<template>
  <view class="page-container">
    <view class="home-container">
      <view class="diy-components" v-for="(item, index) in diyData" :key="index">
		<!-- 轮播图组件（包含顶部导航、搜索框和背景变化效果） -->
		<cSlider v-if="item.type === 'cSlider'" :menu-map="menuMap"/>
		<!-- 公告组件 -->
		<notice v-if="item.type === 'notice'" :item="item" :menu-map="menuMap"/>
		<!-- 快捷功能入口组件 -->
		<sliderGroup v-if="item.type === 'sliderGroup'" :links="item"/>
		<!-- 广告横幅组件 -->
		<ad v-if="item.type === 'ad'"/>
		<!-- 秒杀专区组件 -->
		<seckill v-if="item.type === 'seckill'" :item="item"/>
		<!-- 热销商品组件 -->
		<goods v-if="item.type === 'goods'" :item="item"/>
		<!-- 优惠券组件 -->
		<coupon v-if="item.type === 'coupon'" :item="item"/>
		<!-- 图片矩阵组件 -->
		<picMagic v-if="item.type === 'picMagic'":item="item"/>
		<!-- 推荐商品组件 -->
		<!--<RecommendedSection
		  :products="recommendedProducts"
		  @product-click="handleProductClick"
		  @more-click="handleRecommendedMore"
		/>-->
		<!-- 精选文章组件 -->
		<news v-if="item.type === 'news'" :item="item"/>
	   </view>
    </view>
	<!-- #ifdef H5 -->
	<view class="copyright">
		<a href="https://beian.miit.gov.cn/#/Integrated/index" target="_blank" style="color: #5d5a77;">
		    {{ icp_no }}
		</a>
	</view>
	<!-- #endif -->
	<view></view>
    <custom-tabbar :currentIndex="currentTabbarIndex" />
  </view>
</template>

<script>
import {
	BASE_URL
} from '@/config/app';

// 导入新创建的组件
import cSlider from './components/cSlider.vue'
import notice from './components/notice.vue'
import sliderGroup from './components/sliderGroup.vue'
import ad from './components/ad.vue'
import seckill from './components/seckill.vue'
import goods from './components/goods.vue'
import coupon from './components/coupon.vue'
import picMagic from './components/picMagic.vue'
import Recommended from './components/recommended.vue'
import news from './components/news.vue'
import CustomTabbar from '@/components/customTabbar/customTabbar.vue'
import customTabbarMixin from '@/mixins/customTabbar.js'

export default {
  name: 'Home',
  mixins: [customTabbarMixin],
  components: {
    cSlider,
    notice,
    sliderGroup,
    ad,
    seckill,
    goods,
    coupon,
    picMagic,
    Recommended,
    news,
    CustomTabbar
  },
  data() {
    return {
		seckillTimer: {
			hours: '02',
			minutes: '15',
			seconds: '30'
		},
		seckillTimerInterval: null,
		diyData: [],
		menuMap: ['/pages/index/index', '/pages/category/category', '/pages/cart/cart', '/pages/user/user'],
		storeDomain: [],
		icp_no: ""
    }
  },
  mounted() {
  	this.getHomeData()
  },
  methods: {
    // 格式化时间
    formatTime(date) {
      const hours = date.getHours().toString().padStart(2, '0');
      const minutes = date.getMinutes().toString().padStart(2, '0');
      return `${hours}:${minutes}`;
    },
	// 获取首页数据
	async getHomeData() {
		let res = await this.$api.home.home.get()
		this.diyData = JSON.parse(res.data.diyData)
		this.storeDomain = res.data.storeDomain
		this.icp_no = res.data.copyright
	},
    // 处理搜索
    handleSearch() {
      uni.navigateTo({
      	url: '/pages/index/search'
      })
    },
  }
}
</script>

<style scoped lang="scss">
@import './index.scss';

.page-container {
  min-height: 100vh;
  padding-bottom: 100rpx; // 为自定义tabbar预留空间
  box-sizing: border-box;
}
.copyright {
	text-align: center;
	padding: 20rpx;
	background: #f4f4f4;
}
</style>