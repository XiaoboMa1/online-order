<template>
	<div class="diy-right-box">
		<div class="title-bar">{{ homeForm.title }}</div>
		<el-form ref="form" :model="homeForm" label-width="100px" style="margin-top: 10px" label-position="left">
			<el-form-item label="背景颜色">
				<div style="float: right;text-align: center">
					<el-color-picker v-model="homeForm.bgColor" style="margin-right: 10px"></el-color-picker>
				</div>
			</el-form-item>
		</el-form>

		<el-dialog v-model="dialogVisible" width="1200px" class="image-check-dialog">
			<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogVisible=false" :select-num="1"></Attachment>
		</el-dialog>
	</div>
</template>

<script>
import config from '@/config'
import Attachment from "@/components/attachment";

export default {
	name: "home",
	components: {
		Attachment
	},
	props: {
		comData: {
			type: Object
		}
	},
	data() {
		return {
			dialogVisible: false,
			dialogPageVisible: false,
			homeForm: {
				type: 'home',
				title: '页面设置', // 标题
				bgType: 1, // 背景设置
				bgColor: '#F5F5F5',
				bgStyle: 1,
				bgImg: config.API_URL + '/statics/images/home_bg.png'
			},
			bgType: '适配',
			plusIcon: "el-icon-plus"
		}
	},
	computed: {
		componentData() {
			return JSON.parse(JSON.stringify(this.homeForm));
		},
	},
	watch: {
		componentData: {
			handler(newVal, oldVal) {
				if (!oldVal) {
					return false;
				}

				this.$emit('diy', {type: 'home', form: this.componentData, data: []})
			},
			immediate: true,
			deep: true
		},
		comData: {
			handler(newVal) {
				this.homeForm = newVal
			},
			deep: true
		}
	},
	created() {
		if (this.comData) {
			this.homeForm = this.comData
		}

		this.$emit('diy', {type: 'home', form: this.componentData, data: []})
	},
	methods: {
		selectedImg(file) {
			this.homeForm.bgImg = file[0].url
			this.dialogVisible = false
		},
		// 改变背景
		changeBg(type) {
			this.homeForm.bgStyle = type
			if (type == 1) {
				this.bgType = '适配'
			} else if (type == 2) {
				this.bgType = '平铺'
			} else {
				this.bgType = '拉伸'
			}
		}
	},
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
.img-pic {
	width: 60px;
	height: 60px;
	line-height: 60px;
	text-align: center;
	border: 1px solid #DCDFE6;
}
.image-check-dialog .el-dialog__header {display: none}
.image-check-dialog .el-dialog__body {padding: 0;}
</style>
