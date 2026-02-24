import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/seckill/index`,
		name: "获取秒杀列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/seckill/add`,
		name: "添加描述活动",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/seckill/edit`,
		name: "编辑秒杀活动",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	editInfo: {
		url: `${config.API_URL}/admin/seckill/edit`,
		name: "编辑秒杀活动信息",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/seckill/del`,
		name: "删除秒杀活动",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
}
