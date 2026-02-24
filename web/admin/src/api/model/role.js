import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/role/index`,
		name: "获取角色列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/role/add`,
		name: "新增角色",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/role/edit`,
		name: "编辑角色",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/role/del`,
		name: "删除角色",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
