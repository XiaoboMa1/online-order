<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-tabs v-model="activeName">
				<el-tab-pane label="用户协议" name="first">
					<sc-editor v-model="formOne.content" :height="600"></sc-editor>
					<el-button type="primary" @click="save(1)" style="margin-top: 10px">立即保存</el-button>
				</el-tab-pane>
				<el-tab-pane label="隐私协议" name="second">
					<sc-editor v-model="formTwo.content" :height="600"></sc-editor>
					<el-button type="primary" @click="save(2)" style="margin-top: 10px">立即保存</el-button>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</el-main>
</template>

<script>
import {defineAsyncComponent} from "vue";
const scEditor = defineAsyncComponent(() => import("@/components/scEditor/index.vue"));

export default {
	name: "system_agreement",
	components: {
		scEditor,
	},
	data() {
		return {
			activeName: 'first',
			formOne: {
				type: 1,
				content: ''
			},
			formTwo: {
				type: 2,
				content: ''
			}
		}
	},
	mounted() {
		this.getBaseInfo()
	},
	methods: {
		async getBaseInfo() {
			let res = await this.$API.system.getAgreement.get()
			this.formOne.content = res.data[1]
			this.formTwo.content = res.data[2]
		},
		async save(type) {
			let form = this.formOne
			if (type == 2) {
				form = this.formTwo
			}

			let res = await this.$API.system.setAgreement.post(form)
			if (res.code == 0) {
				this.$message.success(res.msg)
			} else {
				this.$message.error(res.msg)
			}
		}
	}
}
</script>

<style scoped>

</style>
