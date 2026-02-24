<template>
	<div class="login-container">
		<!-- 背景装饰 -->
		<div class="background-decoration">
			<div class="decoration-circle circle-1"></div>
			<div class="decoration-circle circle-2"></div>
			<div class="decoration-circle circle-3"></div>
			<div class="decoration-wave"></div>
		</div>

		<!-- 主要内容区域 -->
		<div class="login-content">
			<!-- 左侧品牌区域 -->
			<div class="brand-section">
				<div class="brand-content">
					<div class="logo-container">
						<div class="logo-icon">
							<img :alt="$CONFIG.APP_NAME" src="/img/logo.png" class="logo-img" />
						</div>
						<h1 class="brand-title">SparkShop</h1>
					</div>
					<h2 class="brand-subtitle">{{ $t("login.slogan") || "智能电商管理平台" }}</h2>
					<p class="brand-description">
						为您提供完整的电商解决方案，助力业务快速发展
					</p>

					<!-- 特性展示 -->
					<div class="features">
						<div class="feature-item">
							<el-icon class="feature-icon"><ShoppingBag /></el-icon>
							<span>商品管理</span>
						</div>
						<div class="feature-item">
							<el-icon class="feature-icon"><DataAnalysis /></el-icon>
							<span>数据分析</span>
						</div>
						<div class="feature-item">
							<el-icon class="feature-icon"><User /></el-icon>
							<span>用户管理</span>
						</div>
						<div class="feature-item">
							<el-icon class="feature-icon"><Money /></el-icon>
							<span>订单处理</span>
						</div>
					</div>
				</div>

				<!-- 版本信息 -->
				<div class="version-info">
					<span>© SparkShop v1.0.0</span>
				</div>
			</div>

			<!-- 右侧登录区域 -->
			<div class="login-section">
				<!-- 登录表单 -->
				<div class="login-form-container">
					<password-form></password-form>
				</div>
			</div>
		</div>
	</div>
</template>

<script>
import passwordForm from "./components/passwordForm";
import {
	ShoppingBag,
	DataAnalysis,
	User,
	Money,
	Moon,
	Sunny
} from '@element-plus/icons-vue';

export default {
	components: {
		passwordForm,
		ShoppingBag,
		DataAnalysis,
		User,
		Money,
		Moon,
		Sunny
	},
	data() {
		return {
			config: {
				lang: this.$TOOL.data.get("APP_LANG") || this.$CONFIG.LANG,
				dark: this.$TOOL.data.get("APP_DARK") || false,
			},
			lang: [
				{
					name: "简体中文",
					value: "zh-cn",
				},
				{
					name: "English",
					value: "en",
				},
			],
			WechatLoginCode: "",
			showWechatLogin: false,
			isWechatLoginResult: false,
		};
	},
	watch: {
		"config.dark"(val) {
			if (val) {
				document.documentElement.classList.add("dark");
				this.$TOOL.data.set("APP_DARK", val);
			} else {
				document.documentElement.classList.remove("dark");
				this.$TOOL.data.remove("APP_DARK");
			}
		},
		"config.lang"(val) {
			this.$i18n.locale = val;
			this.$TOOL.data.set("APP_LANG", val);
		},
	},
	created: function () {
		// 清除可能存在的旧数据
		this.$TOOL.data.remove("TOKEN");
		this.$TOOL.data.remove("USER_INFO");
		this.$TOOL.data.remove("MENU");
		this.$TOOL.data.remove("PERMISSIONS");
		this.$TOOL.data.remove("grid");
		// 清除旧版本的键名
		this.$TOOL.data.remove("SELLER_TOKEN");
		this.$TOOL.data.remove("SELLER_USER_INFO");
		this.$TOOL.data.remove("SELLER_MENU");
		this.$store.commit("clearViewTags");
		this.$store.commit("clearKeepLive");
		this.$store.commit("clearIframeList");
	},
	methods: {
		configDark() {
			this.config.dark = this.config.dark ? false : true;
		},
		configLang(command) {
			this.config.lang = command.value;
		},
		wechatLogin() {
			this.showWechatLogin = true;
			this.WechatLoginCode =
				"SCUI-823677237287236-" + new Date().getTime();
			this.isWechatLoginResult = false;
			setTimeout(() => {
				this.isWechatLoginResult = true;
			}, 3000);
		},
	},
};
</script>

<style scoped>
.login-container {
	width: 100vw;
	height: 100vh;
	position: relative;
	display: flex;
	align-items: center;
	justify-content: center;
	background: #fff;
	overflow: hidden;
}

/* 背景装饰 */
.background-decoration {
	position: absolute;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	pointer-events: none;
	z-index: 1;
}

.decoration-circle {
	position: absolute;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.1);
	animation: float 6s ease-in-out infinite;
}

.circle-1 {
	width: 300px;
	height: 300px;
	top: -150px;
	left: -150px;
	animation-delay: 0s;
}

.circle-2 {
	width: 200px;
	height: 200px;
	top: 20%;
	right: -100px;
	animation-delay: 2s;
}

.circle-3 {
	width: 150px;
	height: 150px;
	bottom: -75px;
	left: 30%;
	animation-delay: 4s;
}

.decoration-wave {
	position: absolute;
	bottom: 0;
	left: 0;
	width: 100%;
	height: 100px;
	background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 120" preserveAspectRatio="none"><path d="M0,0V46.29c47.79,22.2,103.59,32.17,158,28,70.36-5.37,136.33-33.31,206.8-37.5C438.64,32.43,512.34,53.67,583,72.05c69.27,18,138.3,24.88,209.4,13.08,36.15-6,69.85-17.84,104.45-29.34C989.49,25,1113-14.29,1200,52.47V0Z" opacity=".25" fill="%23ffffff"></path><path d="M0,0V15.81C13,36.92,27.64,56.86,47.69,72.05,99.41,111.27,165,111,224.58,91.58c31.15-10.15,60.09-26.07,89.67-39.8,40.92-19,84.73-46,130.83-49.67,36.26-2.85,70.9,9.42,98.6,31.56,31.77,25.39,62.32,62,103.63,73,40.44,10.79,81.35-6.69,119.13-24.28s75.16-39,116.92-43.05c59.73-5.85,113.28,22.88,168.9,38.84,30.2,8.66,59,6.17,87.09-7.5,22.43-10.89,48-26.93,60.65-49.24V0Z" opacity=".5" fill="%23ffffff"></path><path d="M0,0V5.63C149.93,59,314.09,71.32,475.83,42.57c43-7.64,84.23-20.12,127.61-26.46,59-8.63,112.48,12.24,165.56,35.4C827.93,77.22,886,95.24,951.2,90c86.53-7,172.46-45.71,248.8-84.81V0Z" fill="%23ffffff"></path></svg>') repeat-x;
	background-size: 1200px 100px;
	opacity: 0.1;
	animation: wave 10s linear infinite;
}

@keyframes float {
	0%, 100% {
		transform: translateY(0px) rotate(0deg);
	}
	50% {
		transform: translateY(-20px) rotate(10deg);
	}
}

@keyframes wave {
	0% {
		background-position-x: 0;
	}
	100% {
		background-position-x: 1200px;
	}
}

/* 主要内容区域 */
.login-content {
	display: flex;
	width: 100%;
	max-width: 1200px;
	height: 100%;
	max-height: 700px;
	position: relative;
	z-index: 2;
	background: rgba(255, 255, 255, 0.95);
	border-radius: 20px;
	box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
	backdrop-filter: blur(10px);
	margin: 20px;
	overflow: hidden;
}

/* 左侧品牌区域 */
.brand-section {
	flex: 1;
	padding: 60px 50px;
	background: var(--el-color-primary);
	color: white;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	position: relative;
}

.brand-section::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="grain" width="100" height="100" patternUnits="userSpaceOnUse"><circle cx="50" cy="50" r="1" fill="%23ffffff" opacity="0.05"/><circle cx="25" cy="25" r="0.5" fill="%23ffffff" opacity="0.03"/><circle cx="75" cy="75" r="0.5" fill="%23ffffff" opacity="0.03"/></pattern></defs><rect width="100" height="100" fill="url(%23grain)"/></svg>');
	opacity: 0.5;
	pointer-events: none;
}

.brand-content {
	position: relative;
	z-index: 1;
}

.logo-container {
	display: flex;
	align-items: center;
	margin-bottom: 30px;
}

.logo-icon {
	width: 60px;
	height: 60px;
	background: rgba(255, 255, 255, 0.2);
	border-radius: 15px;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 20px;
	backdrop-filter: blur(10px);
	border: 1px solid rgba(255, 255, 255, 0.3);
}

.logo-img {
	height: 40px;
	border-radius: 8px;
}

.brand-title {
	font-size: 36px;
	font-weight: 700;
	margin: 0;
	letter-spacing: -1px;
	background: linear-gradient(45deg, #ffffff, #f0f0f0);
	-webkit-background-clip: text;
	-webkit-text-fill-color: transparent;
	background-clip: text;
}

.brand-subtitle {
	font-size: 24px;
	font-weight: 300;
	margin: 0 0 20px 0;
	opacity: 0.9;
	line-height: 1.4;
}

.brand-description {
	font-size: 16px;
	line-height: 1.6;
	opacity: 0.8;
	margin: 0 0 40px 0;
	font-weight: 300;
}

.features {
	display: grid;
	grid-template-columns: 1fr 1fr;
	gap: 20px;
	margin-top: 40px;
}

.feature-item {
	display: flex;
	align-items: center;
	padding: 15px;
	background: rgba(255, 255, 255, 0.1);
	border-radius: 12px;
	transition: all 0.3s ease;
	backdrop-filter: blur(5px);
	border: 1px solid rgba(255, 255, 255, 0.2);
}

.feature-item:hover {
	background: rgba(255, 255, 255, 0.2);
	transform: translateY(-2px);
	box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.feature-icon {
	font-size: 20px;
	margin-right: 12px;
	opacity: 0.9;
}

.feature-item span {
	font-size: 14px;
	font-weight: 500;
}

.version-info {
	position: relative;
	z-index: 1;
	font-size: 14px;
	opacity: 0.7;
	text-align: center;
	padding: 20px 0;
	border-top: 1px solid rgba(255, 255, 255, 0.2);
}

/* 右侧登录区域 */
.login-section {
	flex: 0 0 480px;
	padding: 40px;
	display: flex;
	flex-direction: column;
	background: #ffffff;
	position: relative;
}

.settings-container {
	display: flex;
	justify-content: flex-end;
	gap: 10px;
	margin-bottom: 20px;
}

.setting-btn {
	width: 40px;
	height: 40px;
	background: #f8f9fa;
	border: 1px solid #e9ecef;
	color: #6c757d;
	transition: all 0.3s ease;
}

.setting-btn:hover {
	background: #e9ecef;
	color: #495057;
	transform: scale(1.05);
}

.login-form-container {
	flex: 1;
	display: flex;
	align-items: center;
	justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1024px) {
	.login-content {
		flex-direction: column;
		max-height: none;
		height: auto;
		margin: 10px;
	}

	.brand-section {
		flex: none;
		padding: 40px 30px;
		min-height: 200px;
	}

	.features {
		grid-template-columns: 1fr 1fr 1fr 1fr;
		gap: 15px;
		margin-top: 20px;
	}

	.feature-item {
		flex-direction: column;
		text-align: center;
		padding: 10px;
	}

	.feature-icon {
		margin-right: 0;
		margin-bottom: 5px;
	}

	.login-section {
		flex: none;
		padding: 30px;
	}
}

@media (max-width: 768px) {
	.login-container {
		padding: 0;
	}

	.login-content {
		margin: 0;
		border-radius: 0;
		height: 100vh;
	}

	.brand-section {
		padding: 30px 20px;
		min-height: 150px;
	}

	.brand-title {
		font-size: 28px;
	}

	.brand-subtitle {
		font-size: 18px;
	}

	.features {
		grid-template-columns: 1fr 1fr;
		margin-top: 15px;
	}

	.login-section {
		padding: 20px;
	}

	.settings-container {
		position: absolute;
		top: 20px;
		right: 20px;
		margin-bottom: 0;
	}
}

/* 深色模式适配 */
:deep(.el-dropdown-item.active) {
	color: #409EFF;
	font-weight: 600;
}
</style>
