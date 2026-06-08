package com.macro.mall.service.impl;

import com.github.pagehelper.PageHelper;
import com.macro.mall.dao.OmsOrderReturnApplyDao;
import com.macro.mall.dto.OmsOrderReturnApplyResult;
import com.macro.mall.dto.OmsReturnApplyQueryParam;
import com.macro.mall.dto.OmsUpdateStatusParam;
import com.macro.mall.mapper.OmsOrderMapper;
import com.macro.mall.mapper.OmsOrderReturnApplyMapper;
import com.macro.mall.model.OmsOrder;
import com.macro.mall.model.OmsOrderReturnApply;
import com.macro.mall.model.OmsOrderReturnApplyExample;
import com.macro.mall.service.OmsOrderReturnApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 订单退货管理Service实现类
 * Created by macro on 2018/10/18.
 */
@Service
public class OmsOrderReturnApplyServiceImpl implements OmsOrderReturnApplyService {
    @Autowired
    private OmsOrderReturnApplyDao returnApplyDao;
    @Autowired
    private OmsOrderReturnApplyMapper returnApplyMapper;
    @Autowired
    private OmsOrderMapper orderMapper;
    @Override
    public List<OmsOrderReturnApply> list(OmsReturnApplyQueryParam queryParam, Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum,pageSize);
        return returnApplyDao.getList(queryParam);
    }

    @Override
    public int delete(List<Long> ids) {
        OmsOrderReturnApplyExample example = new OmsOrderReturnApplyExample();
        example.createCriteria().andIdIn(ids).andStatusEqualTo(3);
        return returnApplyMapper.deleteByExample(example);
    }

    @Override
    public int updateStatus(Long id, OmsUpdateStatusParam statusParam) {
        Integer status = statusParam.getStatus();
        OmsOrderReturnApply returnApply = new OmsOrderReturnApply();
        // 查关联订单
        OmsOrderReturnApply existApply = returnApplyMapper.selectByPrimaryKey(id);
        Long orderId = existApply != null ? existApply.getOrderId() : null;
        if(status.equals(1)){
            //确认退货 → 订单状态改为退货中(status=4)
            returnApply.setId(id);
            returnApply.setStatus(1);
            returnApply.setReturnAmount(statusParam.getReturnAmount());
            returnApply.setCompanyAddressId(statusParam.getCompanyAddressId());
            returnApply.setHandleTime(new Date());
            returnApply.setHandleMan(statusParam.getHandleMan());
            returnApply.setHandleNote(statusParam.getHandleNote());
            if (orderId != null) {
                OmsOrder order = new OmsOrder();
                order.setId(orderId);
                order.setStatus(4); // 退货中
                order.setModifyTime(new Date());
                orderMapper.updateByPrimaryKeySelective(order);
            }
        }else if(status.equals(2)){
            //完成退货 → 订单状态改为已关闭(status=5)
            returnApply.setId(id);
            returnApply.setStatus(2);
            returnApply.setReceiveTime(new Date());
            returnApply.setReceiveMan(statusParam.getReceiveMan());
            returnApply.setReceiveNote(statusParam.getReceiveNote());
            if (orderId != null) {
                OmsOrder order = new OmsOrder();
                order.setId(orderId);
                order.setStatus(5); // 已关闭（退货完成）
                order.setModifyTime(new Date());
                orderMapper.updateByPrimaryKeySelective(order);
            }
        }else if(status.equals(3)){
            //拒绝退货 → 订单恢复原状态(status=3已完成/status=2已收货)
            returnApply.setId(id);
            returnApply.setStatus(3);
            returnApply.setHandleTime(new Date());
            returnApply.setHandleMan(statusParam.getHandleMan());
            returnApply.setHandleNote(statusParam.getHandleNote());
            if (orderId != null) {
                OmsOrder order = new OmsOrder();
                order.setId(orderId);
                order.setStatus(3); // 恢复为已完成
                order.setModifyTime(new Date());
                orderMapper.updateByPrimaryKeySelective(order);
            }
        }else{
            return 0;
        }
        return returnApplyMapper.updateByPrimaryKeySelective(returnApply);
    }

    @Override
    public OmsOrderReturnApplyResult getItem(Long id) {
        return returnApplyDao.getDetail(id);
    }

    @Override
    public OmsOrder getOrderForAudit(Long orderId) {
        return orderMapper.selectByPrimaryKey(orderId);
    }

    @Override
    public List<OmsOrderReturnApply> getHistoryForAudit(String memberUsername, int limit) {
        OmsOrderReturnApplyExample example = new OmsOrderReturnApplyExample();
        example.createCriteria().andMemberUsernameEqualTo(memberUsername);
        example.setOrderByClause("create_time DESC");
        if (limit > 0) {
            com.github.pagehelper.PageHelper.startPage(1, limit);
        }
        return returnApplyMapper.selectByExample(example);
    }

    @Override
    public OmsOrderReturnApply getByOrderId(Long orderId) {
        OmsOrderReturnApplyExample example = new OmsOrderReturnApplyExample();
        example.createCriteria().andOrderIdEqualTo(orderId);
        example.setOrderByClause("create_time DESC");
        List<OmsOrderReturnApply> list = returnApplyMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }
}
