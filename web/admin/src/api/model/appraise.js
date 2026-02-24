import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/appraise/index`,
		name: "评价列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/appraise/del`,
		name: "删除评价",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
}
