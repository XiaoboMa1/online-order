<template>
	<div
		class="component-item"
		:class="{'component-on': (nowComponentIndex == index)}"
		@click="activeComponent(index)">
		<div
			class="goods-list"
			:style="{'padding-left': (item && item.bgMargin || 0) + 'px', 'padding-right': (item && item.bgMargin || 0) + 'px', 'background': (item && item.bgColor) || '#fff'}">
			<div class="goods-title">
				<div class="goods-title-left">热销商品</div>
				<div class="goods-title-more">更多</div>
			</div>
			<div
				class="goods-item2"
				style="padding-bottom: 10px"
				v-for="item2 in (goodsList || [])" :key="item2.id"
				 :style="{'border-radius' : (item && item.bgStyle == 'circle') ? '10px' : ''}">
				<div class="goods-img">
					<img :src="item2.sliderImage" style="width: 180px;height: 160px;"/>
				</div>
				<div class="goods-info">
					<div class="goods-title" v-if="item && item.show_title == 1">
						{{ item2.name }}
					</div>
					<div style="display: flex">
						<div class="goods-price" v-if="item && item.show_price == 1" :style="{'color': item.priceColor}">￥{{ item2.price }}</div>
						<div class="old-price" v-if="item && item.show_origin_price == 1">￥{{ item2.originalPrice }}</div>
					</div>
					<div style="width: 100%;display: flex;justify-content: space-between;margin-top: 5px;">
						<span style="color: #999">已售 0</span>
						<div class="product-plus-btn">
							<el-icon><Plus /></el-icon>
						</div>
					</div>
				</div>
			</div>
		</div>
		<tool
			@upComponent="upComponent(index)"
			@downComponent="downComponent(index)"
			@copyComponent="copyComponent(index)"
			@delComponent="delComponent(index)"
		></tool>
	</div>
</template>

<script>
import tool from '../tool.vue'
import {Plus} from "@element-plus/icons-vue";

export default {
	name: "goodsDisplay",
	components: {
		Plus,
		tool
	},
	props: {
		item: {
			type: Object,
			required: true
		},
		index: {
			type: Number,
			required: true
		},
		nowComponentIndex: {
			type: Number,
			required: true
		},
		goodsList: {
			type: Array,
			default: () => []
		}
	},
	methods: {
		activeComponent(index) {
			this.$emit('activeComponent', index)
		},
		upComponent(index) {
			this.$emit('upComponent', index)
		},
		downComponent(index) {
			this.$emit('downComponent', index)
		},
		copyComponent(index) {
			this.$emit('copyComponent', index)
		},
		delComponent(index) {
			this.$emit('delComponent', index)
		}
	}
}
</script>

<style scoped>
@import '../style.css';
</style>
