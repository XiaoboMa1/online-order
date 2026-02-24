import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/task/index`,
		name: "获取用户标签列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/task/edit`,
		name: "编辑定时任务",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	pause: {
		url: `${config.API_URL}/admin/task/pause`,
		name: "暂停任务",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	resume: {
		url: `${config.API_URL}/admin/task/resume`,
		name: "恢复任务",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/task/del`,
		name: "删除任务",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
