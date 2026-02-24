import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/city/index`,
		name: "城市列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/city/add`,
		name: "新增城市",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/city/edit`,
		name: "编辑城市",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/city/del`,
		name: "删除城市",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	area: {
		url: `${config.API_URL}/admin/city/area`,
		name: "获取区域",
		get: async function(data={}) {
			return await http.get(this.url, data);
		}
	}
}
