<template>
	<el-config-provider :locale="locale" :size="config.size" :zIndex="config.zIndex" :button="config.button">
		<router-view></router-view>
	</el-config-provider>
</template>

<script>
	import { getCurrentInstance } from 'vue'
	import colorTool from '@/utils/color'

	export default {
		name: 'App',
		data() {
			return {
				config: {
					size: "default",
					zIndex: 2000,
					button: {
						autoInsertSpace: false
					}
				}
			}
		},
		computed: {
			locale(){
				const { proxy } = getCurrentInstance()
				return proxy.$i18n.messages[proxy.$i18n.locale].el
			},
		},
		created() {
			//设置主题颜色
		},
		mounted() {
			const { proxy } = getCurrentInstance()
			// 确保在Vite环境下正确获取配置
			const app_color = proxy.$CONFIG?.COLOR || proxy.$TOOL?.data.get('APP_COLOR')
			if(app_color){
				document.documentElement.style.setProperty('--el-color-primary', app_color);
				for (let i = 1; i <= 9; i++) {
					document.documentElement.style.setProperty(`--el-color-primary-light-${i}`, colorTool.lighten(app_color,i/10));
				}
				for (let i = 1; i <= 9; i++) {
					document.documentElement.style.setProperty(`--el-color-primary-dark-${i}`, colorTool.darken(app_color,i/10));
				}
			}
			
			// 确保在Vite环境下正确处理应用加载状态
			const appLoading = document.querySelector('.app-loading');
			if (appLoading) {
				setTimeout(() => {
					appLoading.style.opacity = '0';
					appLoading.style.transition = 'opacity 0.3s';
					setTimeout(() => {
						appLoading.style.display = 'none';
					}, 300);
				}, 500);
			}
		}
	}
</script>

<style lang="scss">
	.primary {
		color: #fff;
		background-color: var(--el-color-primary);
		border-color: var(--el-color-primary);
	}
</style>