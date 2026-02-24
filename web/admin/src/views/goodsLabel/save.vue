<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="ruleForm" label-width="80px">
			<el-form-item label="标签名称" prop="title">
				<el-input v-model="form.title"></el-input>
			</el-form-item>
			<el-form-item label="样式类型" prop="type">
				<el-radio v-model="form.type" :label="1">自定义</el-radio>
				<el-radio v-model="form.type" :label="2">图片</el-radio>
			</el-form-item>
			<el-form-item label="字体颜色" v-if="form.type == 1">
				<el-color-picker v-model="form.font_color"></el-color-picker>
			</el-form-item>
			<el-form-item label="背景颜色" v-if="form.type == 1">
				<el-color-picker v-model="form.bg_color"></el-color-picker>
			</el-form-item>
			<el-form-item label="边框颜色" v-if="form.type == 1">
				<el-color-picker v-model="form.border_color"></el-color-picker>
			</el-form-item>
			<el-form-item label="上传图标" v-if="form.type == 2">
				<ul class="img-list">
					<li v-if="form.bg_img" style="width: 80px;height: 30px;">
						<img :src="form.bg_img" alt="图片" style="width: 80px;height: 30px">
						<div class="img-tools" style="width: 80px">
							<el-icon>
								<component :is="deleteIcon" style="font-size: 14px;color:#fff;" @click="removeIcon()"/>
							</el-icon>
						</div>
					</li>
					<li>
						<div class="addImg" @click="showImage">
							<el-icon>
								<component :is="plusIcon"/>
							</el-icon>
						</div>
					</li>
					<li style="color: #999;font-size: 12px;width: 250px;line-height: 58px;margin-left: 30px">
						建议尺寸：80 * 30 px
					</li>
				</ul>
			</el-form-item>
			<el-form-item label="排序值" prop="sort">
				<el-input v-model="form.sort" type="number"></el-input>
			</el-form-item>
			<el-form-item label="状态" prop="status">
				<el-radio v-model="form.status" :label="1">正常</el-radio>
				<el-radio v-model="form.status" :label="2">禁用</el-radio>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="visible = false">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')" :loading="loading">确 定</el-button>
			</div>
		</template>

		<el-dialog title="" v-model="dialogImgVisible" width="1200px" class="image-check-dialog">
			<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogImgVisible=false" :select-num="1"></Attachment>
		</el-dialog>
	</el-dialog>
</template>

<script>
import Attachment from "@/components/attachment/index.vue";

export default {
	components: {Attachment},
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增商品标签',
				edit: '编辑商品标签',
				show: '查看'
			},
			form: {
				id: 0,
				title: '',
				type: 1,
				bg_color: '#FFFFFF',
				font_color: '#E93939',
				border_color: '#E93939',
				bg_img: '',
				sort: 0,
				status: 1
			},
			rules: {
				title: [
					{required: true, message: '请输入标签名称', trigger: 'blur'}
				],
				type: [
					{required: true, message: '请选择样式类型', trigger: 'blur'}
				],
				status: [
					{required: true, message: '请选择状态', trigger: 'blur'}
				]
			},
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete",
			loading: false,
			visible: false,
			dialogImgVisible: false
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 移除图标
		removeIcon() {
			this.form.bg_img = ''
		},
		showImage() {
			this.dialogImgVisible = true
		},
		selectedImg(item) {
			this.form.bg_img = item[0].url
			this.dialogImgVisible = false
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					this.loading = true
					let res;
					if (this.mode == 'add') {
						res = await this.$API.goodsLabel.add.post(this.form)
					} else {
						res = await this.$API.goodsLabel.edit.post(this.form)
					}
					this.loading = false

					if (res.code == 0) {
						this.$message.success(res.msg)
						this.$emit('success')
					} else {
						this.$message.error(res.msg)
					}
				} else {
					return false;
				}
			})
		},
		// 表单注入数据
		setData(item) {
			this.form.id = item.id
			this.form.title = item.title
			this.form.type = item.type
			this.form.bg_color = item.bg_color
			this.form.font_color = item.font_color
			this.form.border_color = item.border_color
			this.form.bg_img = item.bg_img
			this.form.sort = item.sort
			this.form.status = item.status
		}
	}
}
</script>

<style scoped>
.img-list {
	height: 60px;
	padding-left: 0;
	margin-top: 0;
}
.img-list li:first-child {
	margin-left: 0;
}
.img-list li {
	width: 58px;
	height: 58px;
	float: left;
	margin-left: 5px;
	cursor: pointer;
	position: relative;
}
.addImg {
	height: 56px;
	width: 56px;
	line-height: 56px;
	text-align: center;
	border: 1px dashed rgb(221, 221, 221);
}
ul li {list-style: none}
.image-check-dialog .el-dialog__header {display: none}
.image-check-dialog .el-dialog__body {padding: 0;}
.img-list .img-tools {
	position: absolute;
	width: 58px;
	height: 15px;
	line-height: 15px;
	text-align: center;
	top: 43px;
	background: rgba(0, 0, 0, 0.6);
	cursor: pointer;
}
.tips {
	margin-left: 10px;
	font-size: 12px;
	color: #909399;
}
</style>
