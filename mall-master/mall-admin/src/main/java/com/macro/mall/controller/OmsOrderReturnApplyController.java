package com.macro.mall.controller;

import com.macro.mall.common.api.CommonPage;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.dto.OmsOrderReturnApplyResult;
import com.macro.mall.dto.OmsReturnApplyQueryParam;
import com.macro.mall.dto.OmsUpdateStatusParam;
import com.macro.mall.model.OmsOrder;
import com.macro.mall.model.OmsOrderReturnApply;
import com.macro.mall.service.OmsOrderReturnApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单退货申请管理Controller
 * Created by macro on 2018/10/18.
 */
@Controller
@Api(tags = "OmsOrderReturnApplyController")
@Tag(name = "OmsOrderReturnApplyController", description = "订单退货申请管理")
@RequestMapping("/returnApply")
public class OmsOrderReturnApplyController {
    @Autowired
    private OmsOrderReturnApplyService returnApplyService;

    @ApiOperation("分页查询退货申请")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<CommonPage<OmsOrderReturnApply>> list(OmsReturnApplyQueryParam queryParam,
                                                              @RequestParam(value = "pageSize", defaultValue = "5") Integer pageSize,
                                                              @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum) {
        List<OmsOrderReturnApply> returnApplyList = returnApplyService.list(queryParam, pageSize, pageNum);
        return CommonResult.success(CommonPage.restPage(returnApplyList));
    }

    @ApiOperation("批量删除退货申请")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult delete(@RequestParam("ids") List<Long> ids) {
        int count = returnApplyService.delete(ids);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed();
    }

    @ApiOperation("获取退货申请详情")
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult getItem(@PathVariable Long id) {
        OmsOrderReturnApplyResult result = returnApplyService.getItem(id);
        return CommonResult.success(result);
    }

    @ApiOperation("修改退货申请状态")
    @RequestMapping(value = "/update/status/{id}", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult updateStatus(@PathVariable Long id, @RequestBody OmsUpdateStatusParam statusParam) {
        int count = returnApplyService.updateStatus(id, statusParam);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed();
    }

    @ApiOperation("Agent调用-获取订单信息用于退货审核")
    @RequestMapping(value = "/audit/order/{orderId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<OmsOrder> getOrderInfoForAudit(@PathVariable Long orderId) {
        OmsOrder order = returnApplyService.getOrderForAudit(orderId);
        if (order != null) {
            return CommonResult.success(order);
        }
        return CommonResult.failed("订单不存在");
    }

    @ApiOperation("Agent调用-获取退货申请详情用于审核")
    @RequestMapping(value = "/audit/detail/{applyId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<OmsOrderReturnApplyResult> getDetailForAudit(@PathVariable Long applyId) {
        OmsOrderReturnApplyResult result = returnApplyService.getItem(applyId);
        if (result != null) {
            return CommonResult.success(result);
        }
        return CommonResult.failed("退货申请不存在");
    }

    @ApiOperation("Agent调用-更新退货审核状态")
    @RequestMapping(value = "/audit/status/{applyId}", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult updateAuditStatus(@PathVariable Long applyId,
                                          @RequestParam(defaultValue = "2") Integer status,
                                          @RequestParam(defaultValue = "AI自动审核") String handleMan,
                                          @RequestParam(defaultValue = "") String handleNote) {
        OmsUpdateStatusParam param = new OmsUpdateStatusParam();
        param.setId(applyId);
        param.setStatus(status);
        param.setHandleMan(handleMan);
        param.setHandleNote(handleNote);
        int count = returnApplyService.updateStatus(applyId, param);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("状态更新失败");
    }

    @ApiOperation("Agent调用-获取用户历史退货申请")
    @RequestMapping(value = "/audit/history", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<OmsOrderReturnApply>> getHistoryForAudit(
            @RequestParam String memberUsername,
            @RequestParam(defaultValue = "10") int limit) {
        List<OmsOrderReturnApply> history = returnApplyService.getHistoryForAudit(memberUsername, limit);
        return CommonResult.success(history);
    }

    @ApiOperation("根据订单ID查询关联的退货申请")
    @RequestMapping(value = "/order/{orderId}", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<OmsOrderReturnApply> getByOrderId(@PathVariable Long orderId) {
        OmsOrderReturnApply apply = returnApplyService.getByOrderId(orderId);
        return CommonResult.success(apply);
    }

}
