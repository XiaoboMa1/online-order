import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/goodsAttr/index`,
		name: "获取商品参数列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/goodsAttr/add`,
		name: "添加商品参数",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/goodsAttr/edit`,
		name: "编辑商品参数",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getEditInfo: {
		url: `${config.API_URL}/admin/goodsAttr/edit`,
		name: "获取编辑参数信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/goodsAttr/del`,
		name: "删除商品参数",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
