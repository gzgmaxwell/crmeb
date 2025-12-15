import request from "@/utils/request.js";

//个人中心 我买到的/我卖出的
export function myOrder(params) {
  return request.get("order/myOrder", params, {});
}

//个人中心评价
export function orderReply(data) {
  return request.post("order/reply", data, {});
}
