import customTabbarManager from '@/utils/customTabbarManager'

export default {
	data() {
		return {
			currentTabbarIndex: 0
		}
	},
	onShow() {
		this.updateTabbarIndex()
		// 显示自定义tabbar
		customTabbarManager.show()
	},
	onHide() {
		// 隐藏自定义tabbar
		customTabbarManager.hide()
	},
	methods: {
		// 更新当前页面索引
		updateTabbarIndex() {
			this.currentTabbarIndex = customTabbarManager.getCurrentTabIndex()
		}
	}
}