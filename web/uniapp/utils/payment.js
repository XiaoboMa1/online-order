/**
 * 支付工具类
 * 封装微信支付、支付宝支付和余额支付
 */

class PaymentUtil {
  constructor() {
    this.payLock = false
    this.canAlipay = false
    
    // #ifdef H5
    this.canAlipay = true
    // #endif
    // #ifdef APP-VUE
    this.canAlipay = true
    // #endif
  }

  /**
   * 执行支付
   * @param {Object} options 支付参数
   * @param {String} options.payWay 支付方式：wechat_pay、alipay、balance
   * @param {Object} options.orderData 订单数据
   * @param {String} options.orderNo 订单号
   * @param {Function} options.success 成功回调
   * @param {Function} options.fail 失败回调
   * @param {String} options.successMsg 成功提示信息
   * @param {String} options.failMsg 失败提示信息
   * @param {String} options.successUrl 支付成功后跳转的页面
   * @param {String} options.failUrl 支付失败后跳转的页面
   * @param {Object} options.context 上下文对象（Vue实例）
   */
  async pay(options) {
    const {
      payWay,
      orderData,
      orderNo,
      success,
      fail,
      successMsg = '支付成功',
      failMsg = '支付失败',
      successUrl,
      failUrl,
      context
    } = options

    if (this.payLock) {
      return
    }
    
    this.payLock = true
    
    try {
      let data = orderData
      
      // #ifdef MP
      if (typeof data === 'string') {
        data = JSON.parse(data)
      }
      // #endif
      
      const self = context || this
      
      switch (payWay) {
        case 'wechat_pay':
          await this._wechatPay(data, orderNo, successMsg, failMsg, successUrl, failUrl, self)
          break
        case 'alipay':
          await this._alipayPay(data, orderNo, successMsg, failMsg, successUrl, failUrl, self)
          break
        case 'balance':
          await this._balancePay(orderNo, successMsg, failMsg, successUrl, failUrl, self)
          break
        default:
          self.$tool.msg('不支持的支付方式')
          this.payLock = false
          return
      }
      
      if (success) {
        success()
      }
    } catch (error) {
      console.error('支付错误:', error)
      if (fail) {
        fail(error)
      }
    } finally {
      this.payLock = false
    }
  }

  /**
   * 微信支付
   * @private
   */
  async _wechatPay(data, orderNo, successMsg, failMsg, successUrl, failUrl, self) {
    // #ifdef H5
    window.location.href = data
    // #endif
    
    // #ifdef APP-PLUS
    return new Promise((resolve, reject) => {
      uni.getProvider({
        service: 'payment',
        success: function (payProvider) {
          if (~payProvider.provider.indexOf('wxpay')) {
            uni.requestPayment({
              "provider": "wxpay",
              "orderInfo": {
                "appid": data.appId,
                "partnerid": data.partnerid,
                "prepayid": data.prepayid,
                "package": "Sign=WXPay",
                "noncestr": data.nonceStr,
                "timestamp": data.timeStamp,
                "sign": data.sign
              },
              success: function (payRes) {
                self.$tool.msg(successMsg)
                if (successUrl) {
                  uni.redirectTo({
                    url: `${successUrl}?order_no=${orderNo}`
                  })
                }
                resolve(payRes)
              },
              fail: function (err) {
                self.$tool.msg(failMsg)
                if (failUrl) {
                  uni.redirectTo({
                    url: `${failUrl}?order_no=${orderNo}`
                  })
                }
                reject(err)
              }
            });
          } else {
            self.$tool.msg('当前环境不支持微信支付')
            reject(new Error('当前环境不支持微信支付'))
          }
        },
        fail: function (err) {
          self.$tool.msg('获取支付方式失败')
          reject(err)
        }
      });
    })
    // #endif
    
    // #ifdef MP
    return new Promise((resolve, reject) => {
      uni.requestPayment({
        "provider": "wxpay",
        "appId": data.appId,
        "timeStamp": data.timeStamp,
        "nonceStr": data.nonceStr,
        "package": data.package,
        "signType": data.signType,
        "paySign": data.paySign,
        success: function (payRes) {
          self.$tool.msg(successMsg)
          if (successUrl) {
            uni.redirectTo({
              url: `${successUrl}?order_no=${orderNo}`
            })
          }
          resolve(payRes)
        },
        fail: function (err) {
          self.$tool.msg(failMsg)
          if (failUrl) {
            uni.redirectTo({
              url: `${failUrl}?order_no=${orderNo}`
            })
          }
          reject(err)
        }
      })
    })
    // #endif
  }

  /**
   * 支付宝支付
   * @private
   */
  async _alipayPay(data, orderNo, successMsg, failMsg, successUrl, failUrl, self) {
    // #ifdef H5
    document.querySelector('body').innerHTML = data
    document.forms[0].submit()
    // #endif
    
    // #ifdef APP-PLUS
    return new Promise((resolve, reject) => {
      uni.getProvider({
        service: 'payment',
        success: function (payProvider) {
          if (~payProvider.provider.indexOf('alipay')) {
            uni.requestPayment({
              "provider": "alipay",
              "orderInfo": data,
              success: function (payRes) {
                self.$tool.msg(successMsg)
                if (successUrl) {
                  uni.redirectTo({
                    url: `${successUrl}?order_no=${orderNo}`
                  })
                }
                resolve(payRes)
              },
              fail: function (err) {
                self.$tool.msg(failMsg)
                if (failUrl) {
                  uni.redirectTo({
                    url: `${failUrl}?order_no=${orderNo}`
                  })
                }
                reject(err)
              }
            });
          } else {
            self.$tool.msg('当前环境不支持支付宝支付')
            reject(new Error('当前环境不支持支付宝支付'))
          }
        },
        fail: function (err) {
          self.$tool.msg('获取支付方式失败')
          reject(err)
        }
      });
    })
    // #endif
  }

  /**
   * 余额支付
   * @private
   */
  async _balancePay(orderNo, successMsg, failMsg, successUrl, failUrl, self) {
    self.$tool.msg(successMsg)
    if (successUrl) {
      uni.redirectTo({
        url: `${successUrl}?order_no=${orderNo}`
      })
    }
  }

  /**
   * 处理无需实际支付的情况
   * @param {String} orderNo 订单号
   * @param {String} successMsg 成功提示信息
   * @param {String} successUrl 支付成功后跳转的页面
   * @param {Object} context 上下文对象（Vue实例）
   */
  handleNoPayment(orderNo, successMsg = '支付成功', successUrl, context) {
    const self = context || this
    self.$tool.msg(successMsg)
    if (successUrl) {
      uni.redirectTo({
        url: `${successUrl}?order_no=${orderNo}`
      })
    }
  }

  /**
   * 获取默认支付方式
   * @param {Object} payWay 支付方式配置
   * @returns {String} 默认支付方式
   */
  getDefaultPayWay(payWay) {
    if (payWay.wechat_pay == 1) {
      return 'wechat_pay'
    } else if (this.canAlipay && payWay.alipay == 1) {
      return 'alipay'
    } else if (payWay.balance_pay == 1) {
      return 'balance'
    }
    return ''
  }
}

// 创建单例
const paymentUtil = new PaymentUtil()

export default paymentUtil