package com.zbkj.service.service.impl;

import com.alibaba.fastjson.JSONException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.zbkj.common.enums.MerchantEmployee;
import com.zbkj.common.model.admin.SystemAdmin;
import com.zbkj.common.model.product.Product;
import com.zbkj.common.request.*;
import com.zbkj.common.request.merchant.MerchantProductSearchRequest;
import com.zbkj.common.response.*;
import com.zbkj.common.utils.SecurityUtil;
import com.zbkj.common.vo.MyRecord;
import com.zbkj.common.vo.SimpleProductVo;
import com.zbkj.service.dao.ProductDao;
import com.zbkj.service.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** 移动端商户管理 订单管理 service 调用业务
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
public class ProductEmployeeServiceImpl extends ServiceImpl<ProductDao, Product>
        implements ProductEmployeeService {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private MerchantEmployeeService merchantEmployeeService;

    /**
     * 获取产品列表Admin
     *
     * @param request          筛选参数
     * @param pageParamRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<AdminProductListResponse> getAdminList(ProductSearchRequest request, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.getAdminList(request,pageParamRequest, admin);
    }

    /**
     * 根据id集合获取商品简单信息
     *
     * @param productIds id集合
     * @return 商品信息
     */
    @Override
    public List<SimpleProductVo> getSimpleListInIds(List<Integer> productIds) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getSimpleListInIds(productIds);
    }

    /**
     * 新增产品
     *
     * @param request 新增产品request对象
     * @return 新增结果
     */
    @Override
    public Boolean save(ProductAddRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.save(request);
    }


    /**
     * 更新商品信息
     *
     * @param productRequest 商品参数
     * @return 更新结果
     */
    @Override
    public Boolean update(ProductAddRequest productRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.update(productRequest, admin);
    }

    /**
     * 商品详情（管理端）
     *
     * @param id 商品id
     * @return ProductInfoResponse
     */
    @Override
    public ProductInfoResponse getInfo(Integer id) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return  productService.getInfo(id, admin);
    }

    /**
     * 根据商品tabs获取对应类型的产品数量
     *
     * @return List
     */
    @Override
    public List<ProductTabsHeaderResponse> getTabsHeader(ProductTabsHeaderRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.getTabsHeader(request, admin);
    }

    /**
     * 根据其他平台url导入产品信息
     *
     * @param url 待导入平台url
     * @param tag 1=淘宝，2=京东，3=苏宁，4=拼多多， 5=天猫
     * @return ProductRequest
     */
    @Override
    public ProductResponseForCopyProduct importProductFrom99Api(String url, int tag) throws JSONException, IOException {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.importProductFrom99Api(url,tag,admin);
    }

    /**
     * 商品回收/删除
     *
     * @param request 删除参数
     * @return Boolean
     */
    @Override
    public Boolean deleteProduct(ProductDeleteRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
       return productService.deleteProduct(request, admin);
    }

    /**
     * 恢复已删除的商品
     *
     * @param productId 商品id
     * @return 恢复结果
     */
    @Override
    public Boolean restoreProduct(Integer productId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.restoreProduct(productId, admin);
    }

    /**
     * 添加/扣减库存
     *
     * @param id   商品id
     * @param num  数量
     * @param type 类型：add—添加，sub—扣减
     */
    @Override
    public Boolean operationStock(Integer id, Integer num, String type) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.operationStock(id,num,type);
    }

    /**
     * 下架
     *
     * @param id 商品id
     */
    @Override
    public Boolean offShelf(Integer id) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.offShelf(id, admin);
    }

    /**
     * 上架
     *
     * @param id 商品id
     * @return Boolean
     */
    @Override
    public Boolean putOnShelf(Integer id) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.putOnShelf(id, admin);
    }

    /**
     * 首页商品列表
     *
     * @param pageParamRequest 分页参数
     * @param cid              一级商品分类id，全部传0
     * @return CommonPage
     */
    @Override
    public PageInfo<Product> getIndexProduct(Integer cid, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getIndexProduct(cid, pageParamRequest);
    }

    /**
     * 获取商品移动端列表
     *
     * @param request     筛选参数
     * @param pageRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<ProductFrontResponse> findH5List(ProductFrontSearchRequest request, PageParamRequest pageRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findH5List(request, pageRequest);
    }

    /**
     * 获取移动端商品详情
     *
     * @param id 商品id
     * @return Product
     */
    @Override
    public Product getH5Detail(Integer id) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getH5Detail(id);
    }

    /**
     * 获取购物车商品信息
     *
     * @param productId 商品编号
     * @return Product
     */
    @Override
    public Product getCartByProId(Integer productId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getCartByProId(productId);
    }

    /**
     * 根据日期获取新增商品数量
     *
     * @param date 日期，yyyy-MM-dd格式
     * @return Integer
     */
    @Override
    public Integer getNewProductByDate(String date) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getNewProductByDate(date);
    }

    /**
     * 获取所有未删除的商品
     *
     * @return List<Product>
     */
    @Override
    public List<Product> findAllProductByNotDelete() {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findAllProductByNotDelete();
    }

    /**
     * 模糊搜索商品名称
     *
     * @param productName 商品名称
     * @param merId       商户Id
     * @return List
     */
    @Override
    public List<Product> likeProductName(String productName, Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.likeProductName(productName, merId);
    }

    /**
     * 销售中（上架）商品数量
     *
     * @return Integer
     */
    @Override
    public Integer getOnSaleNum(Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getOnSaleNum(merId);
    }

    /**
     * 强制下架商户所有商品
     *
     * @param merchantId 商户ID
     * @return Boolean
     */
    @Override
    public Boolean forcedRemovalAll(Integer merchantId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.forcedRemovalAll(merchantId);
    }

    /**
     * 平台端商品分页列表
     *
     * @param request          查询参数
     * @param pageParamRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<PlatformProductListResponse> getPlatformPageList(ProductSearchRequest request, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getPlatformPageList(request,pageParamRequest);
    }


    /**
     * 根据id集合查询对应商品列表
     *
     * @param ids 商品id集合 逗号分割
     * @return 商品列表
     */
    @Override
    public List<PlatformProductListResponse> getPlatformListForIds(List<String> ids) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getPlatformListForIds(ids);
    }

    /**
     * 根据id集合以及活动上限加载商品数据
     *
     * @param ids id集合
     * @return 平台商品列表
     */
    @Override
    public List<PlatformProductListResponse> getPlatformListForIdsByLimit(List<String> ids) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getPlatformListForIdsByLimit(ids);
    }

    /**
     * 商品审核
     *
     * @param request 审核参数
     * @return Boolean
     */
    @Override
    public Boolean audit(ProductAuditRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.audit(request);
    }

    /**
     * 强制下加商品
     *
     * @param request 商品id参数
     * @return Boolean
     */
    @Override
    public Boolean forceDown(ProductForceDownRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.forceDown(request);
    }

    /**
     * 是否有商品使用对应的商户商品分类
     *
     * @param id 商户商品分类id
     * @return Boolean
     */
    @Override
    public Boolean isExistStoreCategory(Integer id) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.isExistStoreCategory(id);
    }

    /**
     * 商品增加浏览量
     *
     * @param proId 商品id
     * @return Boolean
     */
    @Override
    public Boolean addBrowse(Integer proId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.addBrowse(proId);
    }

    /**
     * 获取商户推荐商品
     *
     * @param merId 商户id
     * @param num   查询商品数量
     * @return List
     */
    @Override
    public List<ProMerchantProductResponse> getRecommendedProductsByMerId(Integer merId, Integer num) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getRecommendedProductsByMerId(merId, num);
    }

    /**
     * 商户商品列表
     *
     * @param request          搜索参数
     * @param pageParamRequest 分页参数
     * @return List
     */
    @Override
    public PageInfo<Product> findMerchantProH5List(MerchantProductSearchRequest request, PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findMerchantProH5List(request, pageParamRequest);
    }

    /**
     * 判断商品是否使用品牌
     *
     * @param brandId 品牌id
     * @return Boolean
     */
    @Override
    public Boolean isUseBrand(Integer brandId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.isUseBrand(brandId);
    }

    /**
     * 判断商品是否使用平台分类
     *
     * @param categoryId 平台分类id
     * @return Boolean
     */
    @Override
    public Boolean isUsePlatformCategory(Integer categoryId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.isUsePlatformCategory(categoryId);
    }

    /**
     * 查询使用服务保障的商品列表
     *
     * @param gid 服务保障id
     * @return List
     */
    @Override
    public List<Product> findUseGuarantee(Integer gid) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findUseGuarantee(gid);
    }

    /**
     * 判断商品是否使用服务保障
     *
     * @param gid 服务保障id
     * @return Boolean
     */
    @Override
    public Boolean isUseGuarantee(Integer gid) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.isUseGuarantee(gid);
    }

    /**
     * 获取待审核商品数量
     */
    @Override
    public Integer getAwaitAuditNum(Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getAwaitAuditNum(merId);
    }

    /**
     * 下架商品商品
     *
     * @param merId 商户id
     */
    @Override
    public Boolean downByMerId(Integer merId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.downByMerId(merId);
    }

    /**
     * 优惠券商品列表
     *
     * @param request          搜索参数
     */
    @Override
    public PageInfo<Product> getCouponProList(CouponProductSearchRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getCouponProList(request);
    }

    /**
     * 平台端获取商品表头数量
     *
     * @return List
     */
    @Override
    public List<ProductTabsHeaderResponse> getPlatformTabsHeader(ProductTabsHeaderRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.getPlatformTabsHeader(request);
    }

    /**
     * 平台端商品编辑
     *
     * @param request 商品编辑参数
     * @return Boolean
     */
    @Override
    public Boolean platUpdate(ProductPlatUpdateRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.platUpdate(request);
    }

    /**
     * 是否有商品使用运费模板
     *
     * @return Boolean
     */
    @Override
    public Boolean isUseShippingTemplateId(Integer templateId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.isUseShippingTemplateId(templateId);
    }

    /**
     * 商品提审
     */
    @Override
    public Boolean submitAudit(ProductSubmitAuditRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.submitAudit(request,admin);
    }

    /**
     * 快捷添加库存
     *
     * @param request 添加库存参数
     * @return Boolean
     */
    @Override
    public Boolean quickAddStock(ProductAddStockRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.quickAddStock(request, admin);
    }

    /**
     * 商品免审编辑
     *
     * @param request 商品免审编辑参数
     * @return Boolean
     */
    @Override
    public Boolean reviewFreeEdit(ProductReviewFreeEditRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.reviewFreeEdit(request, admin);
    }

    /**
     * 商品无状态判断编辑 谨慎调用
     *
     * @param request 待编辑商品对象
     * @return 编辑结果
     */
    @Override
    public Boolean merchantEmployeeAnyTimeEdit(ProductAnyTimeEditRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.merchantEmployeeAnyTimeEdit(request, admin);
    }

    /**
     * 获取复制商品配置
     *
     * @return copyType 复制类型：1：一号通
     * copyNum 复制条数(一号通类型下有值)
     */
    @Override
    public MyRecord copyConfig() {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.copyConfig(admin);
    }

    /**
     * 复制平台商品
     *
     * @param url 商品链接
     * @return MyRecord
     */
    @Override
    public MyRecord copyProduct(String url) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.copyProduct(url, admin);
    }

    /**
     * 获取商品Map
     *
     * @param proIdList 商品id列表
     * @return Map
     */
    @Override
    public Map<Integer, Product> getMapByIdList(List<Integer> proIdList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.getMapByIdList(proIdList);
    }

    /**
     * 商品搜索分页列表（活动）
     *
     * @param request     搜索参数
     * @param pageRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<ProductActivityResponse> getActivitySearchPage(ProductActivitySearchRequest request, PageParamRequest pageRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.getActivitySearchPage(request, pageRequest,admin);
    }

    /**
     * 商品搜索分页列表（活动）商户端
     *
     * @param request     搜索参数
     * @param pageRequest 分页参数
     * @return PageInfo
     */
    @Override
    public PageInfo<ProductActivityResponse> getActivitySearchPageByMerchant(ProductActivitySearchRequest request, PageParamRequest pageRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.getActivitySearchPageByMerchant(request, pageRequest, admin);
    }

    /**
     * 活动操作库存
     *
     * @param id    商品ID
     * @param num   数量
     * @param sales 销量
     * @param type  类型
     */
    @Override
    public Boolean activityOperationStock(Integer id, Integer num, Integer sales, String type) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.activityOperationStock(id, num,sales,type);
    }


    /**
     * 把商品列表转换为 平台商品商品列表格式
     *
     * @param productList 商品列表
     * @return 平台商品列表格式
     */
    @Override
    public List<PlatformProductListResponse> productListToPlatFromProductListResponse(List<Product> productList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.productListToPlatFromProductListResponse(productList);
    }

    /**
     * 领券中心优惠券商品列表
     *
     * @param couponCategory 优惠券类型：1-商家券, 2-商品券, 3-通用券，4-品类券，5-品牌券，6-跨店券
     * @param pidList        商品ID列表
     * @param linkedData     优惠券关联参数
     * @param pcIdList       商品分类ID列表（3级）
     */
    @Override
    public List<SimpleProductVo> findCouponListLimit3(Integer couponCategory, List<Integer> pidList, String linkedData, List<Integer> pcIdList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findCouponListLimit3(couponCategory, pidList,linkedData,pcIdList);
    }

    /**
     * 系统优惠券商品列表
     *
     * @param couponId         优惠券ID
     * @param couponCategory   优惠券分类
     * @param couponLinkedDate 优惠券关联参数
     * @param pageParamRequest 分页参数
     */
    @Override
    public PageInfo<Product> findCouponProductList(Integer couponId, Integer couponCategory, String couponLinkedDate, SystemCouponProductSearchRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findCouponProductList(couponId,couponCategory,couponLinkedDate,pageParamRequest);
    }

    /**
     * 通过ID获取商品列表
     * @param proIdsList 商品ID列表
     */
    @Override
    public List<Product> findByIds(List<Integer> proIdsList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findByIds(proIdsList);
    }

    /**
     * 通过ID获取商品列表
     * @param proIdsList 商品ID列表
     * @param label admin-管理端，front-移动端
     */
    @Override
    public List<Product> findByIds(List<Integer> proIdsList, String label) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findByIds(proIdsList,label);
    }


    /**
     * 获取首页推荐商品
     *
     * @param message 商品关联标识
     * @param value   分类ID、商户ID、品牌ID
     * @param expand  商品ID字符串
     * @param isHome  是否首页
     */
    @Override
    public List<Product> findHomeRecommended(String message, String value, String expand, boolean isHome) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findHomeRecommended(message, value,expand,isHome);
    }

    /**
     * 推荐商品分页列表
     *
     * @param pageRequest 分页参数
     */
    @Override
    public PageInfo<RecommendProductResponse> findRecommendPage(PageParamRequest pageRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.findRecommendPage(pageRequest);
    }

    /**
     * 会员商品分页列表
     */
    @Override
    public PageInfo<RecommendProductResponse> findMemberPage(PageParamRequest pageParamRequest) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findMemberPage(pageParamRequest);
    }

    /**
     * 校验商品是否可用（移动端可用）
     * @param proId 商品ID
     */
    @Override
    public Boolean validatedCanUseById(Integer proId) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
       return productService.validatedCanUseById(proId);
    }

    /**
     * 根据关键字获取商品所有的品牌ID
     * @param keyword 关键字
     */
    @Override
    public List<Integer> findProductBrandIdByKeyword(String keyword) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findProductBrandIdByKeyword(keyword);
    }

    /**
     * 根据关键字获取商品所有的分类ID
     * @param keyword 关键字
     */
    @Override
    public List<Integer> findProductCategoryIdByKeyword(String keyword) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.findProductCategoryIdByKeyword(keyword);
    }

    /**
     * 设置运费模板
     */
    @Override
    public Boolean setFreightTemplate(ProductFreightTemplateRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.setFreightTemplate(request, admin);
    }

    /**
     * 设置佣金
     */
    @Override
    public Boolean setBrokerage(ProductSetBrokerageRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.setBrokerage(request, admin);
    }

    /**
     * 添加回馈券
     */
    @Override
    public Boolean addFeedbackCoupons(ProductAddFeedbackCouponsRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.addFeedbackCoupons(request,admin);
    }

    /**
     * 批量上架商品
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchUp(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchUp(idList, admin);
    }

    /**
     * 批量商品下架
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchDown(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchDown(idList, admin);
    }

    /**
     * 批量设置运费模板
     */
    @Override
    public Boolean batchSetFreightTemplate(BatchSetProductFreightTemplateRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
       return productService.batchSetFreightTemplate(request, admin);
    }

    /**
     * 批量设置佣金
     */
    @Override
    public Boolean batchSetBrokerage(BatchSetProductBrokerageRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchSetBrokerage(request, admin);
    }

    /**
     * 批量添加回馈券
     */
    @Override
    public Boolean batchAddFeedbackCoupons(BatchAddProductFeedbackCouponsRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchAddFeedbackCoupons(request, admin);
    }

    /**
     * 商品批量加入回收站
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchRecycle(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchRecycle(idList, admin);
    }

    /**
     * 批量删除商品
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchDelete(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchDelete(idList, admin);
    }

    /**
     * 批量恢复回收站商品
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchRestore(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchRestore(idList, admin);
    }

    /**
     * 批量提审商品
     * @param idList 商品ID列表
     */
    @Override
    public Boolean batchSubmitAudit(List<Integer> idList) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        SystemAdmin admin = userService.getSystemAdminByMerchantEmployee();
        return productService.batchSubmitAudit(idList, admin);
    }

    /**
     * 平台端批量设置虚拟销量
     */
    @Override
    public Boolean platBatchSetVirtualSales(BatchSetVirtualSalesRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.platBatchSetVirtualSales(request);
    }

    /**
     * 平台端批量商品审核
     */
    @Override
    public Boolean batchAudit(BatchProductAuditRequest request) {
        merchantEmployeeService.checkShopMangerRoleByUserId(MerchantEmployee.ROLE_PRODUCT.getRoleValue());
        return productService.batchAudit(request);
    }
}

