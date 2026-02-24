<template>
	<div class="component-item"
		 v-if="item && item.type == 'cSlider'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="slider-box" style="padding-left: 10px; padding-right: 10px; margin-top: 2px;">
			<div style="width: 100%;padding: 10px 0px" class="diy-search">
				<img src="@/assets/diy_img/img_1.png" style="width: 62px;height: 31px;"/>
				<el-input
					style="width: calc(100% - 90px)"
					placeholder="请输入内容 如：iphone"
					prefix-icon="el-icon-search">
				</el-input>
			</div>
			<img src="@/assets/diy_img/diy_slider.png" style="margin: 0 auto" :style="{'width': 'calc(100% - ' + (item && item.bgMargin || 0) + 'px)'}">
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

export default {
	name: "cSliderDisplay",
	components: {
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