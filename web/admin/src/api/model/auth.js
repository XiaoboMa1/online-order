import config from "@/config"
import http from "@/utils/request"

export default {
	token: {
		url: `${config.API_URL}/admin/login/doLogin`,
		name: "登录获取TOKEN",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	captcha: {
		url: `${config.API_URL}/admin/login/captcha`,
		name: "验证码",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
}
