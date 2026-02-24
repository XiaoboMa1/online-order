import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/user/index`,
		name: "获取用户列表",
		get: async function (data = {}) {
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/user/add`,
		name: "添加用户",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/user/edit`,
		name: "编辑用户",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	base: {
		url: `${config.API_URL}/admin/user/base`,
		name: "获取用户基础信息",
		get: async function (data = {}) {
			return await http.get(this.url, data);
		}
	},
	balance: {
		url: `${config.API_URL}/admin/user/balance`,
		name: "修改用户余额",
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	}
}
