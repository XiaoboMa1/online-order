<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="400" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" label-width="80px" :rules="rules" ref="ruleForm">
			<el-form-item label="上级地区" v-if="showParent">
				<el-input v-model="pName" :disabled="true"></el-input>
			</el-form-item>
			<el-form-item label="地区编码" prop="id">
				<el-input v-model="form.id" type="number"></el-input>
			</el-form-item>
			<el-form-item label="省份名称" prop="name">
				<el-input v-model="form.name"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<div class="dialog-footer">
				<el-button @click="$emit('closed')">取 消</el-button>
				<el-button type="primary" @click="optSubmit('ruleForm')">确 定</el-button>
			</div>
		</template>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '添加地区',
				edit: '编辑地区',
				show: '查看'
			},
			visible: false,
			showParent: false,
			form: {
				name: "",
				pid: 0,
				level: 1
			},
			pName: "",
			rules: {
				name: [
					{required: true, message: '请输入名称', trigger: 'blur'}
				],
				id: [
					{required: true, message: '请输入地区编码', trigger: 'blur'}
				],
			},
			loading: false
		}
	},
	methods: {
		//显示
		open(mode = 'add', pName, showParent) {
			this.mode = mode
			this.visible = true
			this.pName = pName
			this.showParent = showParent
			return this
		},
		// 表单提交方法
		optSubmit(formName) {
			this.$refs[formName].validate(async (valid) => {
				if (valid) {
					let res;
					if (this.mode == 'edit') {
						res = await this.$API.city.edit.post(this.form)
					} else {
						res = await this.$API.city.add.post(this.form)
					}

					if (res.code == 0) {
						this.dialogVisible = false
						this.$emit('success')
					} else {
						this.$message.error(res.msg);
					}
				}
			});
		},
		setData(item) {
			this.form = item
		}
	}
}
</script>

<style scoped>

</style>

