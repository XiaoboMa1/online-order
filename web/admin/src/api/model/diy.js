import config from "@/config"
import http from "@/utils/request"

export default {
	getEditInfo: {
		url: `${config.API_URL}/admin/diy/info`,
		name: "获取diy信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/diy/edit`,
		name: "设置信息",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getGoodsList: {
		url: `${config.API_URL}/admin/diy/getGoodsList`,
		name: "获取商品信息",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getArticle: {
		url: `${config.API_URL}/admin/diy/getArticle`,
		name: "获取文章信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	getArticleCate: {
		url: `${config.API_URL}/admin/diy/getArticleCate`,
		name: "获取文章信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
