import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/links/index`,
		name: "获取链接列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/links/add`,
		name: "新增链接",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/links/edit`,
		name: "编辑链接",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/links/del`,
		name: "删除链接",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
