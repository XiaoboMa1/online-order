import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/slider/index`,
		name: "获取幻灯列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/slider/add`,
		name: "新增幻灯",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getSliderAddInfo: {
		url: `${config.API_URL}/admin/slider/add`,
		name: "获取新增幻灯信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/slider/edit`,
		name: "编辑幻灯",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getSliderEditInfo: {
		url: `${config.API_URL}/admin/slider/edit`,
		name: "获取编辑幻灯信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/slider/del`,
		name: "删除幻灯",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
