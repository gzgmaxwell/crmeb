package com.zbkj.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbkj.common.exception.CrmebException;
import com.zbkj.common.model.admin.SystemAdmin;
import com.zbkj.common.model.merchant.MerchantAddress;
import com.zbkj.common.request.merchant.MerchantAddressSaveRequest;
import com.zbkj.common.request.merchant.MerchantAddressSearchRequest;
import com.zbkj.common.result.CommonResultCode;
import com.zbkj.common.result.MerchantResultCode;
import com.zbkj.common.utils.SecurityUtil;
import com.zbkj.service.dao.MerchantAddressDao;
import com.zbkj.service.service.EmployeeAddressService;
import com.zbkj.service.service.MerchantAddressService;
import com.zbkj.service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.List;

/**
 * MerchantAddressServiceImpl 接口实现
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
public class EmployeeAddressServiceImpl extends ServiceImpl<MerchantAddressDao, MerchantAddress> implements EmployeeAddressService {

    @Autowired
    private MerchantAddressService merchantAddressService;

    @Autowired
    private UserService userService;

    /**
     * 商户地址列表
     * @param request 请求参数
     * @return List
     */
    @Override
    public List<MerchantAddress> findList(MerchantAddressSearchRequest request) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return merchantAddressService.findList(request, systemAdmin);
    }

    /**
     * 新增商户地址
     * @param request 请求参数
     * @return 新增结果
     */
    @Override
    public Boolean add(MerchantAddressSaveRequest request) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return merchantAddressService.add(request, systemAdmin);
    }

    /**
     * 修改商户地址
     * @param request 请求参数
     * @return 修改结果
     */
    @Override
    public Boolean updateAddress(MerchantAddressSaveRequest request) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
       return merchantAddressService.updateAddress(request, systemAdmin);
    }

    /**
     * 删除商户地址
     * @param id 商户地址ID
     * @return 删除结果
     */
    @Override
    public Boolean delete(Integer id) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return merchantAddressService.delete(id, systemAdmin);
    }

    /**
     * 设置商户默认地址
     * @param id 商户地址ID
     */
    @Override
    public Boolean setDefault(Integer id) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return merchantAddressService.setDefault(id, systemAdmin);
    }

    /**
     * 设置商户地址开启状态
     * @param id 商户地址ID
     */
    @Override
    public Boolean updateShow(Integer id) {
        SystemAdmin systemAdmin = userService.getSystemAdminByMerchantEmployee();
        return merchantAddressService.updateShow(id, systemAdmin);
    }

    @Override
    public MerchantAddress getByIdException(Integer id) {
       return merchantAddressService.getByIdException(id);
    }


}

