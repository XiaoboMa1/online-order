// 自定义tabbar管理器
class CustomTabbarManager {
  constructor() {
    this.isVisible = true
    this.currentTab = 0
    this.tabbarPages = [
      'pages/index/index',
      'pages/category/category',
      'pages/cart/cart',
      'pages/user/user'
    ]
  }

  // 显示自定义tabbar
  show() {
    this.isVisible = true
    // 隐藏系统tabbar
    uni.hideTabBar({
      animation: false
    })
  }

  // 隐藏自定义tabbar
  hide() {
    this.isVisible = false
    // 显示系统tabbar（如果需要）
    uni.showTabBar({
      animation: false
    })
  }

  // 获取当前页面在tabbar中的索引
  getCurrentTabIndex() {
    const pages = getCurrentPages()
    if (pages.length === 0) return 0
    
    const currentPage = pages[pages.length - 1]
    const route = currentPage.route
    
    return this.tabbarPages.indexOf(route)
  }

  // 切换到指定tab
  switchToTab(index) {
    if (index < 0 || index >= this.tabbarPages.length) return
    
    const pagePath = this.tabbarPages[index]
    uni.switchTab({
      url: `/${pagePath}`
    })
  }
}

// 创建单例实例
const customTabbarManager = new CustomTabbarManager()

export default customTabbarManager