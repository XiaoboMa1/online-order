import config from "@/config"
import http from "@/utils/request"

export default {
	financeLog: {
		url: `${config.API_URL}/admin/financeLog/index`,
		name: "余额充值记录",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
