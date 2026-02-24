import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/merchant/shipping/index`,
		name: "运费模板列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/merchant/shipping/add`,
		name: "新增运费模板",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/merchant/shipping/edit`,
		name: "编辑运费模板",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getEditInfo: {
		url: `${config.API_URL}/merchant/shipping/edit`,
		name: "获取运费模板信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/merchant/shipping/del`,
		name: "删除运费模板",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	area: {
		url: `${config.API_URL}/merchant/shipping/area`,
		name: "城市数据",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
}
