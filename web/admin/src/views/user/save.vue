<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="800" destroy-on-close @closed="$emit('closed')">
		<el-form ref="form" :model="form" :rules="rules" label-width="80px">
			<el-row>
				<el-col :span="12">
					<el-form-item label="昵称" prop="nickname">
						<el-input v-model="form.nickname"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="用户密码" prop="password">
						<el-input v-model="form.password" type="password"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="手机号" prop="phone">
						<el-input v-model="form.phone"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="注册时间" prop="registerTime">
						<el-date-picker
							style="width: 100%"
							v-model="form.registerTime"
							type="datetime"
							value-format="YYYY-MM-DD HH:mm:ss">
						</el-date-picker>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="状态" prop="status">
						<el-radio v-model="form.status" :label="1">启用</el-radio>
						<el-radio v-model="form.status" :label="2">禁用</el-radio>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="头像">
						<ul class="img-list">
							<li v-if="form.avatar">
								<img :src="form.avatar.url" alt="图片" style="width: 58px;height: 58px">
								<div class="img-tools">
									<el-icon>
										<component :is="deleteIcon" style="font-size: 14px;color:#fff;" @click="removeImg()"/>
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
						</ul>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="邮箱">
						<el-input v-model="form.email"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="真实姓名">
						<el-input v-model="form.realName"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="用户等级">
						<el-select v-model="form.vipLevel" placeholder="请选择用户等级" clearable style="width: 100%">
							<el-option
								:label="item.title"
								:value="item.level"
								v-for="item in level"
								:key="item.id">
							</el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="用户分组">
						<el-select v-model="form.groupId" placeholder="请选择用户分组" clearable style="width: 100%">
							<el-option
								:label="item.name"
								:value="item.id"
								v-for="item in group"
								:key="item.id">
							</el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="来源">
						<el-select
							v-model="form.sourceId"
							placeholder="请选择来源"
							clearable style="width: 100%">
							<el-option
								:label="item"
								:value="index"
								v-for="(item, index) in source"
								:key="index">
							</el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="生日">
						<el-date-picker
							style="width: 100%"
							v-model="form.birthday"
							type="date"
							value-format="YYYY-MM-DD">
						</el-date-picker>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="12">
					<el-form-item label="身份证">
						<el-input v-model="form.idCard"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="积分">
						<el-input v-model="form.integral" type="number"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row>
				<el-col :span="24">
					<el-form-item label="用户住址">
						<el-input v-model="form.address" :rows="3" type="textarea"></el-input>
					</el-form-item>
				</el-col>
			</el-row>

		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button v-if="mode!=='show'" type="primary" :loading="isSaveIng" @click="submitForm('form')">保 存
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
				add: '新增用户',
				edit: '编辑用户',
				show: '查看'
			},
			dialogVisible: false,
			visible: false,
			isSaveIng: false,
			level: {},
			group: {},
			source: {},
			form: {
				id: 0,
				nickname: '',
				password: '',
				phone: '',
				registerTime: '',
				status: 1,
				avatar: '',
				email: '',
				realName: '',
				vipLevel: '',
				groupId: '',
				sourceId: '',
				birthday: '',
				idCard: '',
				integral: 0,
				address: ''
			},
			//验证规则
			rules: {
				nickname: [
					{required: true, message: '请输入昵称', trigger: 'blur'}
				],
				phone: [
					{required: true, message: '请输入手机号', trigger: 'blur'}
				],
				registerTime: [
					{required: true, message: '请输入注册时间', trigger: 'blur'}
				],
				status: [
					{required: true, message: '请选择状态', trigger: 'blur'}
				],
			},
			plusIcon: "el-icon-plus",
			deleteIcon: "el-icon-delete",
		}
	},
	mounted() {
		if (this.mode == 'add') {
			this.rules.password = [
				{ required: true, message: '请输入密码', trigger: 'blur' }
			]
		}
	},
	watch: {
		mode(newVal) {
			if (newVal == 'add') {
				this.rules.password = [
					{ required: true, message: '请输入密码', trigger: 'blur' }
				]
			} else {
				this.rules.password = []
			}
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
		submitForm(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					let res;
					if (this.mode == 'add') {
						res = await this.$API.user.add.post(this.form)
					} else {
						res = await this.$API.user.edit.post(this.form)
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
		// 选资源
		showImage() {
			this.dialogVisible = true
		},
		selectedImg(file) {
			this.form.avatar = {
				url: file[0].url,
				type: file[0].type,
				path: file[0].path
			}
			this.dialogVisible = false
		},
		// 移除图片
		removeImg() {
			this.form.avatar = ''
		},
		// 表单注入数据
		setData(item) {
			this.form.id = item.id
			this.form.nickname = item.nickname
			this.form.phone = item.phone
			this.form.registerTime = item.registerTime
			this.form.status = item.status
			this.form.avatar = item.avatar
			this.form.email = item.email
			this.form.realName = item.realName
			this.form.vipLevel = (item.vipLevel == 0) ? '' : item.vipLevel
			this.form.groupId = (item.groupId == 0) ? '' : item.groupId
			this.form.sourceId = (item.sourceId == 0) ? '' : item.sourceId + ''
			this.form.birthday = item.birthday
			this.form.idCard = item.idCard
			this.form.integral = item.integral
			this.form.address = item.address

			return this
		},
		setBaseData(data) {
			this.source = data.source
			this.level = data.level
			this.group = data.group
		}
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
