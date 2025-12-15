package com.zbkj.front.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.zbkj.common.enums.MerchantEmployee;
import com.zbkj.common.model.admin.SystemAdmin;
import com.zbkj.common.model.order.Order;
import com.zbkj.common.model.order.OrderDetail;
import com.zbkj.common.request.*;
import com.zbkj.common.response.*;
import com.zbkj.common.utils.SecurityUtil;
import com.zbkj.common.vo.LogisticsResultVo;
import com.zbkj.front.service.EmployeeOrderService;
import com.zbkj.service.dao.OrderDao;
import com.zbkj.service.service.MerchantEmployeeService;
import com.zbkj.service.service.OrderService;
import com.zbkj.service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * OrderServiceImpl 接口实现
 * +----------------------------------------------------------------------
 * | CRMEB [ CRMEB赋能开发者，助力企业发展 ]
 * +----------------------------------------------------------------------
 * | Copyright (c) 2016~2023 https://www.crmeb.com All rights reserved.
 * +----------------------------------------------------------------------
 * | Licensed CRMEB并不是自由软件，未经许可不能去掉CRMEB相关版权
 * +----------------------------------------------------------------------
 * | Author: CRMEB Team <admin@crmeb.com>
 * +----------------------------------------------------------------------
 */
@Service
public class EmployeeOrderServiceImpl extends ServiceImpl<OrderDao, Order> implements EmployeeOrderService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private MerchantEmployeeService merchantEmployeeService;

    /**
     * 根据订单编号获取订单
     *
     * @param orderNo 订单编号
     */
    @Override
    public Order getByOrderNo(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getByOrderNo(orderNo);
    }

    @Override
    public Boolean updatePaid(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.updatePaid(orderNo);
    }

    /**
     * 获取订单
     *
     * @param outTradeNo 商户系统内部的订单号
     */
    @Override
    public Order getByOutTradeNo(String outTradeNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getByOutTradeNo(outTradeNo);
    }

    /**
     * 获取用户订单列表
     *
     * @param userId      用户id
     * @param status      订单状态（-1：全部，0：待支付，1：待发货,2：部分发货， 3：待核销，4：待收货,5：已收货,6：已完成，9：已取消）
     * @param pageRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<Order> getUserOrderList(Integer userId, Integer status, PageParamRequest pageRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getUserOrderList(userId, status, pageRequest);
    }

    /**
     * 获取用户订单列表V1.4
     *
     * @param userId  用户id
     * @param request 搜索参数
     * @return PageInfo
     */
    @Override
    public PageInfo<Order> getUserOrderList_v1_4(Integer userId, OrderFrontListRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getUserOrderList_v1_4(userId, request);
    }

    /**
     * 取消订单
     *
     * @param orderNo 订单编号
     * @param isUser  是否用户取消
     * @return Boolean
     */
    @Override
    public Boolean cancel(String orderNo, Boolean isUser) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.cancel(orderNo, isUser);
    }

    /**
     * 商户端后台分页列表
     *
     * @param request          查询参数
     * @param pageParamRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<MerchantOrderPageResponse> getMerchantAdminPage(OrderSearchRequest request, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getMerchantAdminPage(request, pageParamRequest, systemAdmin);
    }

    /**
     * 获取商户端订单各状态数量
     */
    @Override
    public OrderCountItemResponse getMerchantOrderStatusNum(OrderTabsHeaderRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getMerchantOrderStatusNum(request, systemAdmin);
    }

    /**
     * 订单详情（PC）
     *
     * @param orderNo 订单编号
     * @return OrderAdminDetailResponse
     */
    @Override
    public OrderAdminDetailResponse adminDetail(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.adminDetail(orderNo, systemAdmin);
    }

    /**
     * 发货
     *
     * @param request 发货参数
     * @return Boolean
     */
    @Override
    public Boolean send(OrderSendRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        // 拆单发货
        return orderService.send(request, systemAdmin);
    }

    /**
     * 小票打印
     *
     * @param orderNo 订单编号
     * @return 打印结果
     */
    @Override
    public void printReceipt(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        orderService.printReceipt(orderNo, systemAdmin);
    }

    /**
     * 商户删除订单
     *
     * @param orderNo 订单编号
     * @return Boolean
     */
    @Override
    public Boolean merchantDeleteByOrderNo(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.merchantDeleteByOrderNo(orderNo,systemAdmin);
    }

    /**
     * 商户备注订单
     *
     * @param request 备注参数
     * @return Boolean
     */
    @Override
    public Boolean merchantMark(OrderRemarkRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.merchantMark(request, systemAdmin);
    }

    /**
     * 订单收货
     *
     * @param orderNo 订单号
     */
    @Override
    public Boolean takeDelivery(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.takeDelivery(orderNo);
    }

    /**
     * 平台端后台分页列表
     *
     * @param request          查询参数
     * @param pageParamRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<PlatformOrderPageResponse> getPlatformAdminPage(OrderSearchRequest request, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getPlatformAdminPage(request, pageParamRequest);
    }

    /**
     * 获取平台端订单各状态数量
     */
    @Override
    public OrderCountItemResponse getPlatformOrderStatusNum(OrderTabsHeaderRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getPlatformOrderStatusNum(request);
    }

    /**
     * 订单详情（平台）
     *
     * @param orderNo 订单编号
     * @return PlatformOrderAdminDetailResponse
     */
    @Override
    public PlatformOrderAdminDetailResponse platformInfo(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.platformInfo(orderNo);
    }

    /**
     * 获取订单快递信息(商户端)
     *
     * @param invoiceId 发货单ID
     * @return LogisticsResultVo
     */
    @Override
    public LogisticsResultVo getLogisticsInfoByMerchant(Integer invoiceId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getLogisticsInfoByMerchant(invoiceId,systemAdmin);
    }

    /**
     * 获取订单快递信息
     *
     * @param invoiceId 发货单ID
     * @return LogisticsResultVo
     */
    @Override
    public LogisticsResultVo getLogisticsInfo(Integer invoiceId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getLogisticsInfo(invoiceId);
    }

    /**
     * 核销码核销订单
     *
     * @param verifyCode 核销码
     * @return 核销结果
     */
    @Override
    public Boolean verificationOrderByCode(String verifyCode) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.verificationOrderByCode(verifyCode, systemAdmin);
    }

    /**
     * 根据核销码获取
     *
     * @param verifyCode 授权码
     * @return 待审核订单详情
     */
    @Override
    public MerchantOrderPageResponse getVerificationOrderByCode(String verifyCode) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getVerificationOrderByCode(verifyCode, systemAdmin);
    }

    /**
     * 通过日期获取商品交易件数
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    @Override
    public Integer getOrderProductNumByDate(String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getOrderProductNumByDate(date);
    }

    /**
     * 通过日期获取商品交易成功件数
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    @Override
    public Integer getOrderSuccessProductNumByDate(String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getOrderSuccessProductNumByDate(date);
    }

    /**
     * 通过日期获取订单数量
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    @Override
    public Integer getOrderNumByDate(Integer merId, String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getOrderNumByDate(merId, date);
    }

    /**
     * 通过日期获取支付订单金额
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return BigDecimal
     */
    @Override
    public BigDecimal getPayOrderAmountByDate(Integer merId, String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getPayOrderAmountByDate(merId, date);
    }

    /**
     * 订单细节详情列表
     *
     * @param orderNo 订单号
     * @return 订单细节详情列表
     */
    @Override
    public List<OrderDetail> getDetailList(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getDetailList(orderNo, systemAdmin);
    }

    /**
     * 获取订单发货单列表(商户端)
     *
     * @param orderNo 订单号
     * @return 发货单列表
     */
    @Override
    public List<OrderInvoiceResponse> getInvoiceListByMerchant(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.getInvoiceListByMerchant(orderNo, systemAdmin);
    }

    /**
     * 获取订单发货单列表
     *
     * @param orderNo 订单号
     * @return 发货单列表
     */
    @Override
    public List<OrderInvoiceResponse> getInvoiceList(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getInvoiceList(orderNo);
    }

    /**
     * 获取可以自动完成的订单
     *
     * @param autoCompleteDay 自动完成订单天数
     * @return 可以自动完成的订单列表
     */
    @Override
    public List<Order> findCanCompleteOrder(Integer autoCompleteDay) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.findCanCompleteOrder(autoCompleteDay);
    }

    /**
     * 按订单号批量完成订单
     *
     * @param orderNoList 订单号列表
     * @return Boolean
     */
    @Override
    public Boolean batchCompleteByOrderNo(List<String> orderNoList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.batchCompleteByOrderNo(orderNoList);
    }

    /**
     * 获取订单数量（订单状态， 用户id）
     *
     * @param status 订单状态（0：待支付，1：待发货,2：部分发货， 3：待核销，4：待收货,5：已收货,6：已完成，9：已取消）
     * @param userId 用户ID
     * @return 订单数量
     */
    @Override
    public Integer getCountByStatusAndUid(Integer status, Integer userId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getCountByStatusAndUid(status, userId);
    }

    /**
     * 通过日期获取支付订单数量
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    @Override
    public Integer getPayOrderNumByDate(String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getPayOrderNumByDate(date);
    }

    /**
     * 获取推广订单总金额
     *
     * @param orderNoList 订单编号列表
     * @return BigDecimal
     */
    @Override
    public BigDecimal getSpreadOrderTotalPriceByOrderList(List<String> orderNoList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getSpreadOrderTotalPriceByOrderList(orderNoList);
    }

    /**
     * 订单拆单删除
     *
     * @param orderNo 订单号
     */
    @Override
    public Boolean paySplitDelete(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.paySplitDelete(orderNo);
    }

    /**
     * 通过原始单号获取订单列表
     *
     * @param orderNo 原始单号
     * @return 订单列表
     */
    @Override
    public List<Order> getByPlatOrderNo(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getByPlatOrderNo(orderNo);
    }

    /**
     * 判断用户是否存在待处理订单
     * 待发货、部分发货、待核销
     *
     * @param uid 用户id
     */
    @Override
    public Boolean isExistPendingOrderByUid(Integer uid) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.isExistPendingOrderByUid(uid);
    }

    /**
     * 获取待收货订单
     *
     * @param sendTime 发货时间
     * @return List
     */
    @Override
    public List<Order> findAwaitTakeDeliveryOrderList(String sendTime) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.findAwaitTakeDeliveryOrderList(sendTime);
    }

    /**
     * 获取待发货订单数量
     *
     * @return Integer
     */
    @Override
    public Integer getNotShippingNum(Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getNotShippingNum(merId);
    }

    /**
     * 获取待核销订单数量
     *
     * @return Integer
     */
    @Override
    public Integer getAwaitVerificationNum(Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getAwaitVerificationNum(merId);
    }

    /**
     * 获取用户购买的商品数量
     *
     * @param uid         用户ID
     * @param proId       商品ID
     * @param productType 商品类型
     */
    @Override
    public Integer getProductNumCount(Integer uid, Integer proId, Integer productType) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.getProductNumCount(uid, proId, productType);
    }

    /**
     * 获取某一天的所有数据
     *
     * @param merId 商户id，0为所有商户
     * @param date  日期：年-月-日
     * @return List
     */
    @Override
    public List<Order> findPayByDate(Integer merId, String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.findPayByDate(merId, date);
    }

    /**
     * 获取导出订单列表
     *
     * @param request 请求参数
     */
    @Override
    public List<Order> findExportList(OrderSearchRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.findExportList(request);
    }

    /**
     * 订单是否全部发货（总订单）
     *
     * @param orderNo 商户订单号
     */
    @Override
    public Boolean isAllSendGoods(String orderNo) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.isAllSendGoods(orderNo);
    }

    /**
     * 虚拟发货
     *
     * @param order 商户订单信息
     */
    @Override
    public Boolean virtualShipment(Order order) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        return orderService.virtualShipment(order);
    }

    /**
     * 商户直接退款
     */
    @Override
    public Boolean directRefund(MerchantOrderDirectRefundRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_ORDER.getRoleValue());
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return orderService.directRefund(request,systemAdmin);
    }


}

