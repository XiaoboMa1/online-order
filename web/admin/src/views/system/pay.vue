<template>‘
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-tabs v-model="activeName">
				<el-tab-pane label="微信支付" name="first">
					<el-form ref="form" :model="wechatForm" label-width="130px">
						<el-form-item label="是否开启">
							<el-radio :label="1" v-model="wechatForm.wechat_pay_open">开启</el-radio>
							<el-radio :label="2" v-model="wechatForm.wechat_pay_open">关闭</el-radio>
						</el-form-item>
						<el-form-item label="APP的AppID">
							<el-input v-model="wechatForm.wechat_pay_appId" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="公众号AppID">
							<el-input v-model="wechatForm.wechat_pay_app_id" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="小程序AppID">
							<el-input v-model="wechatForm.wechat_miniapp_id" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="商户ID(Mchid)">
							<el-input v-model="wechatForm.wechat_pay_mchid" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="APIv3密钥(Key)">
							<el-input v-model="wechatForm.wechat_pay_key" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="微信支付证书">
							<el-upload
								class="upload-demo"
								:action="uploadUrl"
								:on-success="successHandle"
								:limit="1"
								:headers="headers"
								:file-list="fileList">
								<el-button size="small" type="primary">点击上传</el-button>
							</el-upload>
						</el-form-item>
						<el-form-item label="微信支付证书密钥">
							<el-upload
								class="upload-demo"
								:action="uploadUrl"
								:headers="headers"
								:on-success="successHandle2"
								:limit="1"
								:file-list="fileList2">
								<el-button size="small" type="primary">点击上传</el-button>
							</el-upload>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveWechat">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="支付宝支付" name="second">
					<el-form ref="form" :model="alipayForm" label-width="130px">
						<el-form-item label="是否开启">
							<el-radio :label="1" v-model="alipayForm.alipay_open">开启</el-radio>
							<el-radio :label="2" v-model="alipayForm.alipay_open">关闭</el-radio>
						</el-form-item>
						<el-form-item label="运行环境">
							<el-radio :label="1" v-model="alipayForm.alipay_mode">正式环境</el-radio>
							<el-radio :label="2" v-model="alipayForm.alipay_mode">沙箱环境</el-radio>
						</el-form-item>
						<el-form-item label="支付应用Appid">
							<el-input v-model="alipayForm.alipay_app_id" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="支付宝应用私钥">
							<el-input v-model="alipayForm.alipay_private_key" type="textarea" style="width: 500px" rows="7"></el-input>
						</el-form-item>
						<el-form-item label="支付宝公钥">
							<el-input v-model="alipayForm.alipay_public_key" type="textarea" style="width: 500px" rows="7"></el-input>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveAlipay">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="余额支付" name="third">
					<el-form ref="form" :model="balanceForm" label-width="130px">
						<el-form-item label="是否开启">
							<el-radio :label="1" v-model="balanceForm.balance_open">开启</el-radio>
							<el-radio :label="2" v-model="balanceForm.balance_open">关闭</el-radio>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveBalance">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</el-main>

</template>

<script>
import config from "@/config";
import tool from '@/utils/tool';
import sysConfig from "@/config";
export default {
	name: "system_pay",
	data() {
		return {
			alipayForm: {},
			wechatForm: {},
			balanceForm: {},
			activeName: 'first',
			fileList: [],
			fileList2: [],
			uploadUrl: config.API_URL + "/admin/system/upload",
			headers: {
				'Authorization': sysConfig.TOKEN_PREFIX + tool.data.get("TOKEN")
			}
		}
	},
	mounted() {
		this.getBaseInfo()
	},
	methods: {
		async getBaseInfo() {
			let res = await this.$API.system.getPayInfo.get()

			this.alipayForm = res.data.alipay
			this.wechatForm = res.data.wechat
			this.balanceForm = res.data.balance

			this.wechatForm.wechat_pay_open = parseInt(this.wechatForm.wechat_pay_open)
			this.alipayForm.alipay_open = parseInt(this.alipayForm.alipay_open)
			this.balanceForm.balance_open = parseInt(this.balanceForm.balance_open)
			this.alipayForm.alipay_mode = parseInt(this.alipayForm.alipay_mode)

			if (this.wechatForm.wechat_pay_cert !== '') {
				this.fileList = [{
					name: this.wechatForm.wechat_pay_cert,
					url: this.wechatForm.wechat_pay_cert
				}]
			}

			if (this.wechatForm.wechat_pay_pem !== '') {
				this.fileList2 = [{
					name: this.wechatForm.wechat_pay_pem,
					url: this.wechatForm.wechat_pay_pem
				}]
			}
		},
		// 保存alipay
		async saveAlipay() {
			let res = await this.$API.system.setPayInfo.post(this.alipayForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 保存微信
		async saveWechat() {
			let res = await this.$API.system.setPayInfo.post(this.wechatForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 保存余额支付
		async saveBalance() {
			let res = await this.$API.system.setPayInfo.post(this.balanceForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 上传微信支付证书
		successHandle(file) {
			this.fileList = [{
				name: file.data.name,
				url: file.data.path
			}]

			this.wechatForm.wechat_pay_cert = file.data.path
		},
		// 微信支付证书密钥
		successHandle2(file) {
			this.fileList2 = [{
				name: file.data.name,
				url: file.data.path
			}]

			this.wechatForm.wechat_pay_pem = file.data.path
		}
	}
}
</script>

<style scoped>
.upload-demo {
	width: 500px;
}

.upload-demo .el-upload-list {
	width: 500px;
}

.upload-demo .el-upload-list__item {
	width: 500px;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.upload-demo .el-upload-list__item-name {
	width: calc(500px - 30px);
	display: inline-block;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}
</style>
