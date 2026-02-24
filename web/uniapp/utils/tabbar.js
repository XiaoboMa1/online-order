// Tabbar页面管理工具
import customTabbarManager from './customTabbarManager.js';

/**
 * 页面显示时更新tabbar状态
 */
export function onTabPageShow() {
  try {
    // 获取当前页面在tabbar中的索引
    const currentIndex = customTabbarManager.getCurrentTabIndex();
    
    // 更新当前选中的tab
    customTabbarManager.currentTab = currentIndex;
    
    // 确保自定义tabbar可见
    customTabbarManager.show();
    
    // #ifdef MP-WEIXIN
    // 微信小程序环境下，确保 tabbar 正确显示当前选中状态
    const app = getApp();
    if (app && typeof app.getTabBar === 'function' && app.getTabBar()) {
      const tabbar = app.getTabBar();
      tabbar.setData({
        selected: currentIndex
      });
      tabbar.getCartCount && tabbar.getCartCount();
    }
    // #endif
    
    console.log('Tabbar状态已更新，当前索引:', currentIndex);
  } catch (error) {
    console.error('更新tabbar状态失败:', error);
  }
}

/**
 * 获取当前tabbar索引
 */
export function getCurrentTabIndex() {
  return customTabbarManager.getCurrentTabIndex();
}

/**
 * 切换到指定tab
 */
export function switchToTab(index) {
  return customTabbarManager.switchToTab(index);
}

export default {
  onTabPageShow,
  getCurrentTabIndex,
  switchToTab
};