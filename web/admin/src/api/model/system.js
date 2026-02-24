import config from "@/config"
import http from "@/utils/request"

export default {
	getBaseInfo: {
		url: `${config.API_URL}/admin/system/index`,
		name: "系统设置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setBase: {
		url: `${config.API_URL}/admin/system/index`,
		name: "系统设置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getPayInfo: {
		url: `${config.API_URL}/admin/system/pay`,
		name: "获取支付配置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setPayInfo: {
		url: `${config.API_URL}/admin/system/pay`,
		name: "设置支付配置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getMiniapp: {
		url: `${config.API_URL}/admin/system/miniapp`,
		name: "获取支付配置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setMiniapp: {
		url: `${config.API_URL}/admin/system/miniapp`,
		name: "设置支付配置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getExpress: {
		url: `${config.API_URL}/admin/system/express`,
		name: "获取物流配置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setExpress: {
		url: `${config.API_URL}/admin/system/express`,
		name: "设置物流配置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getSms: {
		url: `${config.API_URL}/admin/system/sms`,
		name: "获取短信配置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setSms: {
		url: `${config.API_URL}/admin/system/sms`,
		name: "设置短信配置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getStore: {
		url: `${config.API_URL}/admin/system/store`,
		name: "获取存储配置",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setStore: {
		url: `${config.API_URL}/admin/system/store`,
		name: "设置存储配置",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	getAgreement: {
		url: `${config.API_URL}/admin/system/agreement`,
		name: "获取用户协议",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	setAgreement: {
		url: `${config.API_URL}/admin/system/agreement`,
		name: "设置用户协议",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
}
