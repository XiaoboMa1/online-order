import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/goodsRule/index`,
		name: "获取商品规格列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/goodsRule/add`,
		name: "添加商品规格",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/goodsRule/edit`,
		name: "编辑商品规格",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getEditInfo: {
		url: `${config.API_URL}/admin/goodsRule/edit`,
		name: "获取编辑规格信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/goodsRule/del`,
		name: "删除商品规格",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	getRuleByGoodsId: {
		url: `${config.API_URL}/admin/goodsRule/getRuleByGoodsId`,
		name: "获取商品规格",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
