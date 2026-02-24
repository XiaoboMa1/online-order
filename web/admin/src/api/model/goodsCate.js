import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/goodsCate/index`,
		name: "获取商品分类列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/goodsCate/add`,
		name: "添加商品分类",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/goodsCate/edit`,
		name: "编辑商品分类",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getEditInfo: {
		url: `${config.API_URL}/admin/goodsCate/edit`,
		name: "获取编辑商品信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/goodsCate/del`,
		name: "删除商品分类",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
