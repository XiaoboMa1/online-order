<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-tabs v-model="activeName">
				<el-tab-pane label="短信配置" name="first">
					<el-form ref="form" :model="form" label-width="120px">
						<el-form-item label="短信KeyID">
							<el-input v-model="form.access_key_id" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="短信KeySecret">
							<el-input v-model="form.access_key_secret" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="短信签名">
							<el-input v-model="form.sign_name" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="save">立即保存</el-button>
						</el-form-item>
					</el-form>
					<div style="margin-top: 30px;font-size: 13px">* 系统默认使用的短信是 "阿里云短信",
						<a href="https://www.aliyun.com/product/sms" target="_blank" style="color: red"> 点击此处去购买。 </a></div>
				</el-tab-pane>
				<el-tab-pane label="模板设置" name="second">
					<el-form ref="form" :model="form" label-width="180px">
						<el-form-item label="通用模板CODE">
							<el-input v-model="form.com_sms_code" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="用户登录模板CODE">
							<el-input v-model="form.login_sms_code" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="用户注册模板CODE">
							<el-input v-model="form.reg_sms_code" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="密码找回模板CODE">
							<el-input v-model="form.forget_sms_code" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="手机号码绑定模板CODE">
							<el-input v-model="form.bind_sms_code" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="save">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</el-main>
</template>

<script>
export default {
	name: "system_sms",
	data() {
		return {
			form: {},
			activeName: 'first'
		}
	},
	mounted() {
		this.getBaseInfo()
	},
	methods: {
		async getBaseInfo() {
			let res = await this.$API.system.getSms.get()
			this.form = res.data
		},
		async save() {
			let res = await this.$API.system.setSms.post(this.form)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		}
	}
}
</script>

<style scoped>

</style>

