<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ sliderForm.title }}</div>
		<el-tabs v-model="cTitleActive">
			<el-tab-pane label="内容设置" name="first">
				<el-button @click="dialogVisible = true">设置轮播图</el-button>
			</el-tab-pane>
		</el-tabs>
	</div>

	<el-dialog
		v-model="dialogVisible"
		width="1000px"
		destroy-on-close
		:close-on-click-modal="false"
	>
		<iframe src="/#/slider/index" width="100%" height="600px" border="none"></iframe>
	</el-dialog>
</template>

<script>
import '@/assets/alifont/iconfont.css'

export default {
	name: "cSlider",
	props: {
		comData: {
			type: Object
		}
	},
	data() {
		return {
			sliderForm: {
				title: '轮播图',
				type: 'cSlider',
				sliderStyle: 'square', // 轮播图样式
				borderMargin: 10, // 左右边距
				pageMargin: 2, // 页面间距
				content: [
					{
						title: '',
						link: '',
						pic: ''
					}
				],
			},
			sliderData: [], // 幻灯图
			cTitleActive: 'first',
			dialogVisible: false,
			dialogPageVisible: false,
			nowIndex: 0,
			bgTitle: '直角'
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.sliderForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				this.$emit('diy', {type: 'cSlider', form: this.componentData, data: []})
			},
			deep: true
		},
		comData: {
			handler(newVal) {
				this.sliderForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.sliderForm = this.comData
		}
	},
	mounted() {

	},
	methods: {
		// 改变样式
		changeBgStyle(type) {
			this.sliderForm.sliderStyle = type
			if (type == 'square') {
				this.bgTitle = '直角'
			} else {
				this.bgTitle = '圆角'
			}
		}
	}
}
</script>

<style scoped>
.slider-item {
	display: flex;
	position: relative;
}
.slider-img {
	width: 60px;
	height: 60px;
	border: 1px solid #DCDFE6;
	cursor: pointer;
	line-height: 60px;
	text-align: center;
	color: #DCDFE6;
}
.slider-link {
	width: calc(100% - 60px);
	cursor: pointer;
}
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
.notice-item {
	margin-top: 23px;
	padding: 20px 10px 10px 10px;
	border: 1px solid #eee;
	-webkit-box-shadow: 0 0 10px #eee;
	box-shadow: 0 0 10px #eee;
	position: relative;
}
</style>
