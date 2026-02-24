import config from "@/config"
import http from "@/utils/request"

export default {
	list: {
		url: `${config.API_URL}/admin/articleCate/index`,
		name: "获取文章分类列表",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	},
	add: {
		url: `${config.API_URL}/admin/articleCate/add`,
		name: "新增文章分类",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	edit: {
		url: `${config.API_URL}/admin/articleCate/edit`,
		name: "编辑文章分类",
		post: async function(data={}){
			return await http.post(this.url, data);
		}
	},
	del: {
		url: `${config.API_URL}/admin/articleCate/del`,
		name: "删除文章分类",
		get: async function(data={}){
			return await http.get(this.url, data);
		}
	}
}
