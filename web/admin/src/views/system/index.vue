<template>
	<el-main>
		<el-card class="box-card" shadow="never">
			<el-tabs v-model="activeName">
				<el-tab-pane label="网站设置" name="first">
					<el-form ref="form" :model="baseForm" label-width="100px">
						<el-form-item label="站点开启">
							<el-radio :label="1" v-model="baseForm.is_open">开启</el-radio>
							<el-radio :label="2" v-model="baseForm.is_open">关闭</el-radio>
						</el-form-item>
						<el-form-item label="网站名称">
							<el-input v-model="baseForm.website_title" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="网站地址">
							<el-input v-model="baseForm.website_url" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="H5地址">
							<el-input v-model="baseForm.h5_domain" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="ICP备案号">
							<el-input v-model="baseForm.icp_no" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="公安备案号">
							<el-input v-model="baseForm.police_no" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="公司地址">
							<el-input v-model="baseForm.address" style="width: 500px" type="textarea" rows="3"></el-input>
						</el-form-item>
						<el-form-item label="联系电话">
							<el-input v-model="baseForm.tel" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="邮箱">
							<el-input v-model="baseForm.email" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="统计代码">
							<el-input v-model="baseForm.census_code" style="width: 500px" type="textarea" rows="3"></el-input>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveBase">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="商城基础设置" name="second">
					<el-form ref="form" :model="shopBaseForm" label-width="200px">
						<el-form-item label="自动收货时间">
							<el-input v-model="shopBaseForm.auto_receive_time" style="width: 500px" type="number"></el-input> 天
						</el-form-item>
						<el-form-item label="自动好评时间">
							<el-input v-model="shopBaseForm.auto_goods_appraise" style="width: 500px" type="number"></el-input> 天
						</el-form-item>
						<el-form-item label="警戒库存数">
							<el-input v-model="shopBaseForm.warning_store" style="width: 500px" type="number"></el-input>
						</el-form-item>
						<el-form-item label="普通商品未支付取消订单时间">
							<el-input v-model="shopBaseForm.com_unpaid_cancel_time" style="width: 500px" type="number"></el-input> 小时
						</el-form-item>
						<el-form-item label="砍价未支付取消订单时间">
							<el-input v-model="shopBaseForm.cut_unpaid_cancel_time" style="width: 500px" type="number"></el-input> 小时
						</el-form-item>
						<el-form-item label="秒杀未支付订单取消时间">
							<el-input v-model="shopBaseForm.seckill_unpaid_cancel_time" style="width: 500px" type="number"></el-input> 小时
						</el-form-item>
						<el-form-item label="拼团未支付取消订单时间">
							<el-input v-model="shopBaseForm.collage_unpaid_cancel_time" style="width: 500px" type="number"></el-input> 小时
						</el-form-item>
						<el-form-item label="余额充值未支付订单取消时间">
							<el-input v-model="shopBaseForm.recharge_balance_cancel_time" style="width: 500px" type="number"></el-input> 小时
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveShopBase">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="用户等级配置" name="third">
					<el-form ref="form" :model="shopUserLevelForm" label-width="150px">
						<el-form-item label="用户等级启用">
							<el-radio :label="1" v-model="shopUserLevelForm.user_level_open">开启</el-radio>
							<el-radio :label="2" v-model="shopUserLevelForm.user_level_open">关闭</el-radio>
						</el-form-item>
						<el-form-item label="每消费1元增送经验值">
							<el-input v-model="shopUserLevelForm.give_points" style="width: 500px" type="number"></el-input>
						</el-form-item>
						<!--<el-form-item label="签到赠送积分">
							<el-input v-model="shopUserLevelForm.sign_give_points" style="width: 500px" type="number"></el-input>
						</el-form-item>-->
						<el-form-item>
							<el-button type="primary" @click="saveUserLevel">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
				<el-tab-pane label="售后退款配置" name="fourth">
					<el-form ref="form" :model="shopRefundForm" label-width="150px">
						<el-form-item label="售后有效期">
							<el-input v-model="shopRefundForm.refund_validate_day" style="width: 500px" type="number"></el-input>
							<span style="color: #999">天</span>
						</el-form-item>
						<el-form-item label="退货收货人姓名">
							<el-input v-model="shopRefundForm.receive_user" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="退货收货人地址">
							<el-input v-model="shopRefundForm.receive_address" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="退货收货人电话">
							<el-input v-model="shopRefundForm.receive_phone" style="width: 500px"></el-input>
						</el-form-item>
						<el-form-item label="仅退款原因">
							<el-input v-model="shopRefundForm.only_refund" style="width: 500px" type="textarea" rows="6"></el-input>
							<span style="color: #999">一行一条</span>
						</el-form-item>
						<el-form-item label="退货退款原因">
							<el-input v-model="shopRefundForm.goods_refund" style="width: 500px" type="textarea" rows="6"></el-input>
							<span style="color: #999">一行一条</span>
						</el-form-item>
						<el-form-item>
							<el-button type="primary" @click="saveRefund">立即保存</el-button>
						</el-form-item>
					</el-form>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</el-main>
</template>

<script>
export default {
	name: "system_index",
	data() {
		return {
			baseForm: {},
			shopBaseForm: {},
			shopUserLevelForm: {},
			shopRefundForm: {},
			activeName: 'first',
			dialogVisible: false,
			imgType: ''
		}
	},
	mounted() {
		this.getBaseInfo()
	},
	methods: {
		async getBaseInfo() {
			let res = await this.$API.system.getBaseInfo.get()

			this.baseForm = res.data.base
			this.shopBaseForm = res.data.shopBase
			this.shopUserLevelForm = res.data.shopUserLevel
			this.shopRefundForm = res.data.shopRefund

			this.baseForm.is_open = parseInt(this.baseForm.is_open)
			this.baseForm.join_sms = parseInt(this.baseForm.join_sms)
			this.shopUserLevelForm.user_level_open = parseInt(this.shopUserLevelForm.user_level_open)
		},
		// 保存基础
		async saveBase() {
			let res = await this.$API.system.setBase.post(this.baseForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 商品基础信息
		async saveShopBase() {
			let res = await this.$API.system.setBase.post(this.shopBaseForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 用户配置
		async saveUserLevel() {
			let res = await this.$API.system.setBase.post(this.shopUserLevelForm)
			if (res.code == 0) {
				this.$message.success('保存成功')
			} else {
				this.$message.error(res.msg)
			}
		},
		// 退款配置
		async saveRefund() {
			let res = await this.$API.system.setBase.post(this.shopRefundForm)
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
