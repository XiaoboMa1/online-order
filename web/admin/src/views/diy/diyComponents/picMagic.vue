<template>
	<div class="component-item"
		 v-if="item && item.type == 'picMagic'"
		 :class="{'component-on': (nowComponentIndex == index)}"
		 @click="activeComponent(index)">
		<div class="magic-box">
			<div class="diy-style-1"
				 v-if="item && item.style == 1"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px',
				 'margin-left': item.bgMargin + 'px',
				 'margin-right': item.bgMargin + 'px',
				 'margin-top': item.pageMargin + 'px'}"
			>
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="empty-img-box" v-if="!item.images || !item.images[0]">
						<i class="el-icon-picture"></i>
					</div>
					<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
				</div>
			</div>
			<div class="diy-style-2"
				 v-if="item && item.style == 2"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 'margin-top': item.pageMargin + 'px'}">
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="style-2-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[0]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
					</div>
					<div class="style-2-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[1]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[1] ? (storeDomain[item.images[1].url.type] + item.images[1].url.path) : ''" v-else>
					</div>
				</div>
			</div>
			<div class="diy-style-3"
				 v-if="item && item.style == 3"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 'margin-top': item.pageMargin + 'px'}">
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="style-3-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[0]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
					</div>
					<div class="style-3-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[1]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[1] ? (storeDomain[item.images[1].url.type] + item.images[1].url.path) : ''" v-else>
					</div>
					<div class="style-3-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[2]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[2] ? (storeDomain[item.images[2].url.type] + item.images[2].url.path) : ''" v-else>
					</div>
				</div>
			</div>
			<div class="diy-style-4"
				 v-if="item && item.style == 4"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 'margin-top': item.pageMargin + 'px'}">
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="style-left" style="border-right:none">
						<div class="empty-img-box" v-if="!item.images || !item.images[0]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
					</div>
					<div class="style-right">
						<div class="style-top" style="border-bottom:none;height: 95px;">
							<div class="empty-img-box" v-if="!item.images || !item.images[1]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[1] ? (storeDomain[item.images[1].url.type] + item.images[1].url.path) : ''" v-else>
						</div>
						<div class="style-down">
							<div class="empty-img-box" v-if="!item.images || !item.images[2]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[2] ? (storeDomain[item.images[2].url.type] + item.images[2].url.path) : ''" v-else>
						</div>
					</div>
				</div>
			</div>
			<div class="diy-style-5"
				 v-if="item && item.style == 5"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 'margin-top': item.pageMargin + 'px'}">
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="style-5-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[0]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
					</div>
					<div class="style-5-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[1]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[1] ? (storeDomain[item.images[1].url.type] + item.images[1].url.path) : ''" v-else>
					</div>
					<div class="style-5-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[2]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[2] ? (storeDomain[item.images[2].url.type] + item.images[2].url.path) : ''" v-else>
					</div>
					<div class="style-5-item">
						<div class="empty-img-box" v-if="!item.images || !item.images[3]">
							<i class="el-icon-picture"></i>
						</div>
						<img :src="item.images && item.images[3] ? (storeDomain[item.images[3].url.type] + item.images[3].url.path) : ''" v-else>
					</div>
				</div>
			</div>
			<div class="diy-style-6"
				 v-if="item && item.style == 6"
				 :style="{'background': item.bgColor, 'border-radius': (item.bgStyle == 'circle') ? '12px' : '0px', 'margin-top': item.pageMargin + 'px'}">
				<div class="item-box" :style="{'margin-left': item.bgMargin + 'px', 'margin-right': item.bgMargin + 'px'}">
					<div class="style-left" style="border-right:none">
						<div class="style-top" style="border-bottom:none">
							<div class="empty-img-box" v-if="!item.images || !item.images[0]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[0] ? (storeDomain[item.images[0].url.type] + item.images[0].url.path) : ''" v-else>
						</div>
						<div class="style-down">
							<div class="empty-img-box" v-if="!item.images || !item.images[1]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[1] ? (storeDomain[item.images[1].url.type] + item.images[1].url.path) : ''" v-else>
						</div>
					</div>
					<div class="style-right">
						<div class="style-top" style="border-bottom:none">
							<div class="empty-img-box" v-if="!item.images || !item.images[2]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[2] ? (storeDomain[item.images[2].url.type] + item.images[2].url.path) : ''" v-else>
						</div>
						<div class="style-down">
							<div class="empty-img-box" v-if="!item.images || !item.images[3]">
								<i class="el-icon-picture"></i>
							</div>
							<img :src="item.images && item.images[3] ? (storeDomain[item.images[3].url.type] + item.images[3].url.path) : ''" v-else>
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
	</div>
</template>

<script>
import tool from '../tool.vue'

export default {
	name: "picMagicDisplay",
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
		},
		storeDomain: {
			type: Object,
			default: () => ({})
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