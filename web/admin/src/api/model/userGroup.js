import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/userGroup/index`,
		name: "获取用户分组列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/userGroup/add`,
		name: "新增用户分组",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/userGroup/edit`,
		name: "编辑用户分组",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/userGroup/del`,
		name: "删除用户分组",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
