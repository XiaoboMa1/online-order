<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ couponForm.title }}</div>
		<el-form ref="form" :model="couponForm" label-width="80px" style="margin-top: 10px" label-position="left">
			<el-form-item label="背景颜色">
				<el-color-picker v-model="couponForm.bgColor" style="float: right"></el-color-picker>
			</el-form-item>
			<!--<el-form-item label="主题颜色">
				<el-color-picker v-model="couponForm.themeColor" style="float: right"></el-color-picker>
			</el-form-item>-->
			<el-form-item label="背景样式">
				<span style="flex: 1">{{ styleTitle }}</span>
				<div class="tool-bar">
					<span class="iconfont icon-checkbox tool-icon" :class="{'primary': couponForm.bgStyle == 'square'}" @click="changeBg('square')"></span>
					<span class="iconfont icon-yuanjiao tool-icon" :class="{'primary': couponForm.bgStyle == 'circle'}" @click="changeBg('circle')"></span>
				</div>
			</el-form-item>
			<el-form-item label="背景边距">
				<el-slider
					v-model="couponForm.bgMargin"
					input-size="mini"
					show-input>
				</el-slider>
			</el-form-item>
			<el-form-item label="页面间距">
				<el-slider
					v-model="couponForm.pageMargin"
					input-size="mini"
					show-input>
				</el-slider>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import '@/assets/alifont/iconfont.css'

export default {
	name: "coupon",
	props: {
		comData: {
			type: Object
		}
	},
	data() {
		return {
			couponForm: {
				type: 'coupon',
				title: '优惠券', // 标题
				bgColor: '#fff', // 背景颜色
				themeColor: '#e93323', // 主题颜色
				bgStyle: 'square', // 背景样式
				bgMargin: 0, // 背景边距
				pageMargin: 0 // 页面间距
			},
			styleTitle: '直角'
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.couponForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				this.$emit('diy', {type: 'coupon', form: this.componentData, data: []})
			},
			deep: true
		},
		comData: {
			handler(newVal) {
				this.couponForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.couponForm = this.comData

			if (this.couponForm.bgStyle == 'square') {
				this.styleTitle = '直角'
			} else {
				this.styleTitle = '圆角'
			}
		}
	},
	methods: {
		// 设置背景
		changeBg(type) {
			this.couponForm.bgStyle = type
			if (type == 'square') {
				this.styleTitle = '直角'
			} else {
				this.styleTitle = '圆角'
			}
		}
	}
}
</script>

<style scoped>
.title-bar {
	width: 80%;
	height: 45px;
	line-height: 45px;
	color: #000;
	border-radius: 4px;
	font-size: 14px;
	font-weight: 700;
}
.tool-bar {
	display: flex;
	border: 1px solid #DCDFE6;
	border-radius: 5px;
}
.tool-icon {
	width: 48px;
	height: 32px;
	text-align: center;
	cursor: pointer;
}
</style>
