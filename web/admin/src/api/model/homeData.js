import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/index/home`,
		name: "获取首页统计数据",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	password: {
		url: `${config.API_URL}/admin/index/password`,
		name: "修改密码",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getPort: {
		url: `${config.API_URL}/admin/index/getPort`,
		name: "获取端口",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
}
