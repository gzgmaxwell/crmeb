import request from "@/utils/request.js";

//商品消息列表
export function orderPage(params) {
  return request.get("order/orderPage", params, {});
}

//对话列表
export function orderQaas(params) {
  return request.get("order/orderQaas", params, {});
}
