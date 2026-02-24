<template>
	<div class="modern-login-form">
		<!-- 登录表单标题 -->
		<div class="form-header">
			<h2 class="form-title">欢迎回来</h2>
			<p class="form-subtitle">请登录您的管理员账号</p>
		</div>

		<!-- 登录表单 -->
		<el-form ref="loginForm" :model="form" :rules="rules" label-width="0" size="large" class="login-form">
			<el-form-item prop="user" class="form-item">
				<div class="input-group">
					<label class="input-label">用户名</label>
					<div class="input-wrapper">
						<el-input
							v-model="form.user"
							clearable
							:placeholder="$t('login.userPlaceholder') || '请输入用户名'"
							class="modern-input"
							prefix-icon="User"
						></el-input>
					</div>
				</div>
			</el-form-item>

			<el-form-item prop="password" class="form-item">
				<div class="input-group">
					<label class="input-label">密码</label>
					<div class="input-wrapper">
						<el-input
							v-model="form.password"
							clearable
							show-password
							:placeholder="$t('login.PWPlaceholder') || '请输入密码'"
							class="modern-input"
							prefix-icon="Lock"
						></el-input>
					</div>
				</div>
			</el-form-item>

			<el-form-item prop="captcha" class="form-item">
				<div class="input-group">
					<label class="input-label">验证码</label>
					<div class="captcha-container">
						<div class="input-wrapper captcha-input">
							<el-input
								v-model="form.captcha"
								clearable
								placeholder="请输入验证码"
								class="modern-input"
								prefix-icon="Key"
							></el-input>
						</div>
						<div class="captcha-display">
							<div class="captcha-image-container">
								<el-image
									:src="captchaSrc"
									class="captcha-image"
									@click="changeCaptcha"
									fit="cover"
								>
								</el-image>
							</div>
						</div>
					</div>
				</div>
			</el-form-item>

			<el-form-item class="submit-item">
				<el-button
					type="primary"
					class="login-button"
					:loading="islogin"
					@click="login"
				>
					<template v-if="!islogin">
						<span>{{ $t('login.signIn') || '登 录' }}</span>
					</template>
					<template v-else>
						<span>登录中...</span>
					</template>
				</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
	import { User, Lock, Key, RefreshRight } from '@element-plus/icons-vue'

	export default {
		components: {
			User,
			Lock,
			Key,
			RefreshRight
		},
		data() {
			return {
				userType: 'admin',
				form: {
					user: "",
					password: "",
					autologin: false,
					captcha: '',
					key: ''
				},
				captchaSrc: '',
				rules: {
					user: [
						{required: true, message: this.$t('login.userError'), trigger: 'blur'}
					],
					password: [
						{required: true, message: this.$t('login.PWError'), trigger: 'blur'}
					],
					captcha: [
						{required: true, message: '请输入验证码', trigger: 'blur'}
					]
				},
				islogin: false,
			}
		},
		mounted() {
			// 确保在Vite环境下正确加载验证码
			this.changeCaptcha()

			document.onkeydown = (event) => {
                var e = event || window.event;
                if (e && e.keyCode == 13) {
                    this.login();
                }
            }
		},
		methods: {
			// 更换验证码
			async changeCaptcha() {
				try {
					let res = await this.$API.auth.captcha.get()
					if (res && res.data) {
						this.captchaSrc = res.data.captchaImage
						this.form.key = res.data.captchaId
					}
				} catch (error) {
					console.error("获取验证码失败:", error)
					this.$message.error("获取验证码失败")
				}
			},
			async login() {
				var validate = await this.$refs.loginForm.validate().catch(()=>{})
				if(!validate){ return false }

				this.islogin = true
				var data = {
					username: this.form.user,
					password: this.form.password,
					captcha: this.form.captcha,
					key: this.form.key
				}
				
				try {
					//获取token
					var user = await this.$API.auth.token.post(data)
					if (user.code == 0) {
						this.$TOOL.data.set("TOKEN", user.data.token)
						this.$TOOL.data.set("USER_INFO", user.data.userInfo)

						// 获取菜单
						if (!user.data.menu || user.data.menu.length ==0) {
							this.islogin = false
							this.$alert("当前用户无任何菜单权限，请联系系统管理员", "无权限访问", {
								type: 'error',
								center: true
							})
							return false
						}
						
						console.log("登录成功，保存菜单数据:", user.data.menu);
						this.$TOOL.data.set("MENU", user.data.menu)
						//this.$TOOL.data.set("PERMISSIONS", menu.data.permissions)

						// 等待数据保存完成后再跳转
						this.$nextTick(() => {
							this.$router.replace({
								path: '/'
							})
							this.$message.success("登录成功")
						})
					}else{
						this.$message.warning(user.msg)
						this.changeCaptcha()
						return false
					}
				} catch (error) {
					console.error("登录失败:", error)
					this.$message.error("登录失败，请稍后重试")
					this.changeCaptcha()
				} finally {
					this.islogin = false
				}
			},
		}
	}
</script>

<style scoped>
/* 主容器 */
.modern-login-form {
	width: 100%;
	max-width: 400px;
	margin: 0 auto;
	padding: 0;
}

/* 表单头部 */
.form-header {
	text-align: center;
	margin-bottom: 40px;
	padding: 0 20px;
}

.form-title {
	font-size: 32px;
	font-weight: 700;
	color: #1a1a1a;
	margin: 0 0 12px 0;
	letter-spacing: -0.5px;
}

.form-subtitle {
	font-size: 16px;
	color: #666;
	margin: 0;
	font-weight: 400;
	line-height: 1.5;
}

/* 表单样式 */
.login-form {
	padding: 0 20px;
	margin-bottom: 30px;
}

.form-item {
	margin-bottom: 24px;
}

.input-group {
	width: 100%;
	margin-bottom: 0;
}

.input-label {
	display: block;
	font-size: 14px;
	font-weight: 600;
	color: #333;
	margin-bottom: 8px;
	letter-spacing: 0.5px;
}

.input-wrapper {
	position: relative;
	width: 100%;
}

/* 输入框样式 */
.modern-input {
	width: 100%;
}

.modern-input :deep(.el-input__wrapper) {
	border: 2px solid #e1e5e9;
	border-radius: 12px;
	height: 52px;
	padding: 0 16px;
	background: #ffffff;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	box-shadow: none;
}

.modern-input :deep(.el-input__wrapper):hover {
	border-color: #c0c4cc;
}

.modern-input :deep(.el-input__wrapper.is-focus) {
	border-color: #409EFF;
	box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.modern-input :deep(.el-input__inner) {
	font-size: 16px;
	color: #333;
	font-weight: 400;
	height: 48px;
	line-height: 48px;
}

.modern-input :deep(.el-input__inner::placeholder) {
	color: #999;
	font-weight: 300;
}

.modern-input :deep(.el-input__prefix) {
	left: 16px;
	color: #666;
	transition: color 0.3s ease;
}

.modern-input :deep(.el-input__wrapper.is-focus .el-input__prefix) {
	color: #409EFF;
}

.modern-input :deep(.el-input__suffix) {
	right: 16px;
}

/* 验证码样式 */
.captcha-container {
	display: flex;
	gap: 12px;
	align-items: flex-end;
	width: 100%;
	align-items: center;
}

.captcha-input {
	flex: 1;
}

.captcha-display {
	display: flex;
}

.captcha-image-container {
	position: relative;
	display: inline-block;
	width: 120px;
	height: 52px;
}

.captcha-image {
	width: 100%;
	height: 100%;
	border-radius: 8px;
	cursor: pointer;
	transition: all 0.3s ease;
	overflow: hidden;
	display: block;
}

.captcha-image:hover {
	border-color: #409EFF;
	box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.captcha-error {
	display: flex;
	align-items: center;
	justify-content: center;
	height: 100%;
	font-size: 12px;
	color: #999;
	background: #f8f9fa;
	border-radius: 6px;
}

.refresh-captcha {
	position: absolute;
	top: 4px;
	right: 4px;
	width: 28px;
	height: 28px;
	padding: 0;
	border-radius: 6px;
	background: rgba(255, 255, 255, 0.9);
	border: 1px solid rgba(0, 0, 0, 0.1);
	color: #666;
	transition: all 0.3s ease;
	display: flex;
	align-items: center;
	justify-content: center;
	min-height: auto;
}

.refresh-captcha:hover {
	background: #f0f0f0;
	color: #409EFF;
	transform: rotate(180deg);
}

/* 登录按钮 */
.submit-item {
	margin-bottom: 0;
	margin-top: 32px;
}

.login-button {
	width: 100%;
	height: 52px;
	font-size: 16px;
	font-weight: 600;
	border-radius: 12px;
	letter-spacing: 1px;
	background: var(--el-color-primary);
	border: none;
	transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
	position: relative;
	overflow: hidden;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8px;
}

.login-button:hover {
	transform: translateY(-2px);
	box-shadow: 0 8px 25px rgba(102, 126, 234, 0.35);
}

.login-button:active {
	transform: translateY(0);
}

.login-button.is-loading {
	background: linear-gradient(135deg, #a0a0a0 0%, #808080 100%);
	animation: pulse 1.5s infinite;
}

/* 表单底部 */
.form-footer {
	text-align: center;
	padding: 24px 20px 0;
	border-top: 1px solid #f0f0f0;
	margin-top: 20px;
}

.footer-note {
	font-size: 13px;
	color: #888;
	margin: 0;
	line-height: 1.6;
}

.footer-link {
	color: #409EFF;
	text-decoration: none;
	transition: color 0.3s ease;
}

.footer-link:hover {
	color: #337ecc;
	text-decoration: underline;
}

/* 错误状态 */
:deep(.el-form-item.is-error .modern-input .el-input__wrapper) {
	border-color: #F56C6C !important;
	box-shadow: 0 0 0 3px rgba(245, 108, 108, 0.1) !important;
}

:deep(.el-form-item.is-error .input-label) {
	color: #F56C6C;
}

:deep(.el-form-item.is-error .modern-input .el-input__prefix) {
	color: #F56C6C !important;
}

/* 动画效果 */
@keyframes pulse {
	0% {
		box-shadow: 0 0 0 0 rgba(102, 126, 234, 0.7);
	}
	70% {
		box-shadow: 0 0 0 10px rgba(102, 126, 234, 0);
	}
	100% {
		box-shadow: 0 0 0 0 rgba(102, 126, 234, 0);
	}
}

/* 响应式设计 */
@media (max-width: 480px) {
	.form-header {
		padding: 0 10px;
		margin-bottom: 30px;
	}

	.form-title {
		font-size: 28px;
	}

	.login-form {
		padding: 0 10px;
	}

	.form-footer {
		padding: 20px 10px 0;
	}

	.captcha-container {
		flex-direction: column;
		gap: 12px;
		align-items: stretch;
	}

	.captcha-display {
		flex: none;
		align-self: center;
	}

	.captcha-image-container {
		width: 100px;
		height: 44px;
	}
}
</style>