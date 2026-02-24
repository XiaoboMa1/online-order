/**
 * @description 自动import导入所有 vuex 模块
 */

import { createStore } from 'vuex';

// Vite环境下使用import.meta.glob替代require.context
const modules = {}

// 使用Vite的glob导入store模块
const storeModules = import.meta.glob('./modules/*.js', { eager: true })

Object.keys(storeModules).forEach((key) => {
	const moduleName = key.replace(/^\.\/modules\/(.*)\.js$/, '$1')
	modules[moduleName] = storeModules[key].default
})

export default createStore({
	modules
});
