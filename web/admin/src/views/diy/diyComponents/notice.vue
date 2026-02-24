<template>
	<div
		class="component-item"
		v-if="item && item.type == 'notice'"
		:class="{'component-on': (nowComponentIndex == index)}"
		@click="activeComponent(index)">
		<div class="diy-notice"
			 :style="{'background': (item && item.bgColor) || '#fff', 'border-radius': (item && item.bgStyle == 'circle') ? '6px' : '0px', 'margin-top': (item && item.pageMargin || 0) + 'px', 'margin-left': (item && item.bgMargin || 0) + 'px', 'margin-right': (item && item.bgMargin || 0) + 'px'}">
			<div class="icon">
				<img src="@/assets/diy_img/laba.png" style="width: 20px;height: 20px"/>
			</div>
			<div class="notice-content" :style="{'color': (item && item.fontColor) || '#000', 'font-size': (item && item.fontSize || 12) + 'px', 'text-align': (item && item.textAlign) || 'left'}">{{ item && item.content && item.content[0] && item.content[0].title || ''}}</div>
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
	name: "noticeDisplay",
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