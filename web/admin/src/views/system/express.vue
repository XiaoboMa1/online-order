<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-form ref="form" :model="form" label-width="100px">
				<el-form-item label="AppKey">
					<el-input v-model="form.app_key" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="AppSecret">
					<el-input v-model="form.app_secret" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item label="AppCode">
					<el-input v-model="form.app_code" style="width: 500px"></el-input>
				</el-form-item>
				<el-form-item>
					<el-button type="primary" @click="save">立即保存</el-button>
				</el-form-item>
			</el-form>
			<div style="margin-top: 30px;font-size: 13px">* 您可以点击链接前往购买
				<a href="https://market.aliyun.com/detail/cmapi021863#sku=yuncode15863000017?source=5176.29345612&userCode=fgszb6au" target="_blank" style="color: red"> https://market.aliyun.com/detail/cmapi021863#sku=yuncode15863000017?source=5176.29345612&userCode=fgszb6au</a>
			</div>
		</el-card>
	</el-main>
</template>

<script>
export default {
	name: "system_express",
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
			let res = await this.$API.system.getExpress.get()
			this.form = res.data
		},
		async save() {
			let res = await this.$API.system.setExpress.post(this.form)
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

