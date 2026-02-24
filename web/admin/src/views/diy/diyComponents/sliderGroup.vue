<template>
	<div class="component-item"
		 v-if="item && item.type == 'sliderGroup'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="menu-group" :style="{'margin-left': item.borderMargin + 'px', 'margin-right': item.borderMargin + 'px', 'margin-top': item.pageMargin + 'px', 'background': item.bgColor}">
			<div class="menu-item" v-for="(item2,index) in (item && item.content || [])" :key="index">
				<el-image :src="item2.icon" style="width: 45px;height: 45px;"></el-image>
				<div class="menu-title" :style="{'font-size': item.fontSize + 'px'}">{{ item2.title }}</div>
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

export default {
	name: "sliderGroupDisplay",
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