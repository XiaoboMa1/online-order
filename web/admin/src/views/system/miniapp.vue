<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-form ref="form" :model="form" label-width="100px">
				<el-form-item label="appId">
					<el-input v-model="form.miniapp_app_id" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="AppSecret">
					<el-input v-model="form.miniapp_app_secret" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item>
					<el-button type="primary" @click="save">立即保存</el-button>
				</el-form-item>
			</el-form>
		</el-card>
	</el-main>
</template>

<script>
export default {
	name: "system_miniapp",
	data() {
		return {
			form: {},
		}
	},
	mounted() {
		this.getBaseInfo()
	},
	methods: {
		async getBaseInfo() {
			let res = await this.$API.system.getMiniapp.get();
			this.form = res.data
		},
		async save() {
			let res = await this.$API.system.setMiniapp.post(this.form)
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
