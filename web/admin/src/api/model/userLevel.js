import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/userLevel/index`,
		name: "获取用户等级列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/userLevel/add`,
		name: "新增用户等级",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/userLevel/edit`,
		name: "编辑用户等级",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/userLevel/del`,
		name: "删除用户等级",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
