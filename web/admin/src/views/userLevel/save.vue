<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="800" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="form" label-width="140px">
			<el-form-item label="等级名称" prop="title">
				<el-input v-model="form.title"></el-input>
			</el-form-item>
			<el-form-item label="等级值" prop="level">
				<el-input v-model="form.level" type="number"></el-input>
			</el-form-item>
			<el-form-item label="享受折扣">
				<el-input v-model="form.discount" type="number" placeholder="例如：9折填写90，98折填写 98"></el-input>
			</el-form-item>
			<el-form-item label="解锁需经验值达到" prop="experience">
				<el-input v-model="form.experience" type="number"></el-input>
			</el-form-item>
			<el-form-item label="图标" prop="icon">
				<ul class="img-list">
					<li v-if="form.icon">
						<img :src="form.icon.url" alt="图片" style="width: 58px;height: 58px">
						<div class="img-tools">
							<el-icon>
								<component :is="deleteIcon" style="font-size: 14px;color:#fff;" @click="removeImg()"/>
							</el-icon>
						</div>
					</li>
					<li>
						<div class="addImg" @click="showImage(1)">
							<el-icon>
								<component :is="plusIcon"/>
							</el-icon>
						</div>
					</li>
				</ul>
			</el-form-item>
			<el-form-item label="背景图" prop="cardBg">
				<ul class="img-list">
					<li v-if="form.cardBg">
						<img :src="form.cardBg.url" alt="图片" style="width: 58px;height: 58px">
						<div class="img-tools">
							<el-icon>
								<component :is="deleteIcon" style="font-size: 14px;color:#fff;" @click="removeBgImg()"/>
							</el-icon>
						</div>
					</li>
					<li>
						<div class="addImg" @click="showImage(2)">
							<el-icon>
								<component :is="plusIcon"/>
							</el-icon>
						</div>
					</li>
				</ul>
			</el-form-item>
			<el-form-item label="是否显示" prop="status">
				<el-radio v-model="form.status" :label="1">显示</el-radio>
				<el-radio v-model="form.status" :label="2">隐藏</el-radio>
			</el-form-item>
			<el-form-item label="等级说明" prop="remark">
				<el-input v-model="form.remark" type="textarea" rows="3"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button v-if="mode!=='show'" type="primary" :loading="isSaveIng" @click="optSubmit('form')">保 存
			</el-button>
		</template>

		<el-dialog title="" v-model="dialogVisible" width="1200px" class="image-check-dialog">
			<Attachment :need-select="true" @selected-img="selectedImg" @close-dialog="dialogVisible=false" :select-num="1"></Attachment>
		</el-dialog>
	</el-dialog>
</template>

<script>

import Attachment from "@/components/attachment";

export default {
	emits: ['success', 'closed'],
	components: {
		Attachment
	},
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增用户等级',
				edit: '编辑用户等级',
				show: '查看'
			},
			nowType: 1,
			dialogVisible: false,
			visible: false,
			isSaveIng: false,
			form: {
				id: 0,
				title: '',
				level: 0,
				discount: '100.00',
				experience: 0,
				icon: '',
				cardBg: '',
				status: 1,
				remark: ''
			},
			rules: {
				title: [
					{required: true, message: '请输入等级名称', trigger: 'blur'}
				],
				level: [
					{required: true, message: '请输入等级值', trigger: 'blur'}
				],
				discount: [
					{required: true, message: '请输入折扣值', trigger: 'blur'}
				],
				experience: [
					{required: true, message: '请输入解锁经验值', trigger: 'blur'}
				],
				icon: [
					{required: true, message: '请设置等级图标', trigger: 'blur'}
				],
				cardBg: [
					{required: true, message: '请设置背景图', trigger: 'blur'}
				],
				status: [
					{required: true, message: '请选择状态', trigger: 'blur'}
				],
				remark: [
					{required: true, message: '请输入等级说明', trigger: 'blur'}
				]
			},
			loading: false,
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete",
			QuestionFilled: 'el-icon-QuestionFilled'
		}
	},
	methods: {
		//显示
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					let res;
					if (this.mode == 'add') {
						res = await this.$API.userLevel.add.post(this.form)
					} else {
						res = await this.$API.userLevel.edit.post(this.form)
					}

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
			this.form.level = item.level
			this.form.discount = item.discount
			this.form.experience = item.experience
			this.form.icon = item.icon
			this.form.cardBg = item.cardBg
			this.form.status = item.status
			this.form.remark = item.remark
		},
		// 选资源
		showImage(type) {
			this.nowType = type
			this.dialogVisible = true
		},
		selectedImg(file) {
			if (this.nowType == 1) {
				this.form.icon = {
					url: file[0].url,
					type: file[0].type,
					path: file[0].path
				}
			} else {
				this.form.cardBg = {
					url: file[0].url,
					type: file[0].type,
					path: file[0].path
				}
			}

			this.dialogVisible = false
		},
		// 移除图片
		removeImg() {
			this.form.icon = ''
		},
		// 移除背景图
		removeBgImg() {
			this.form.cardBg = ''
		},
	}
}
</script>

<style scoped>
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
</style>
