import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/article/index`,
		name: "获取文章列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/article/add`,
		name: "新增文章",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getAddInfo: {
		url: `${config.API_URL}/admin/article/add`,
		name: "获取新增信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/article/edit`,
		name: "编辑文章",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getEditInfo: {
		url: `${config.API_URL}/admin/article/edit`,
		name: "获取文章内容",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/article/del`,
		name: "删除文章",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
