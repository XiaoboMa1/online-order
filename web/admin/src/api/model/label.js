import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/label/index`,
		name: "获取用户标签列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/label/add`,
		name: "新增用户标签",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/label/edit`,
		name: "编辑用户标签",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/label/del`,
		name: "删除用户标签",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
