/**
 * @description 自动import导入所有 api 模块
 */

// Vite环境下使用import.meta.glob替代require.context
const modules = {}

// 使用Vite的glob导入API模块
const apiModules = import.meta.glob('./model/*.js', { eager: true })

Object.keys(apiModules).forEach((key) => {
	const moduleName = key.replace(/^\.\/model\/(.*)\.js$/, '$1')
	modules[moduleName] = apiModules[key].default
})

export default modules
