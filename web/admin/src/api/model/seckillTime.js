import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/seckillTime/index`,
		name: "获取秒杀时间列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/seckillTime/add`,
		name: "新增秒杀时间",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/seckillTime/edit`,
		name: "编辑秒杀时间",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/seckillTime/del`,
		name: "删除秒杀时间",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
