import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/goodsLabel/index`,
		name: "获取商品标签列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/goodsLabel/add`,
		name: "新增商品标签",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/goodsLabel/edit`,
		name: "编辑商品标签",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/goodsLabel/del`,
		name: "删除商品标签",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
