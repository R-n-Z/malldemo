package org.example.service;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import org.example.agent.tool.audit.DateTimeCalculateTools;
import org.example.agent.tool.audit.ExactMatchTools;
import org.example.agent.tool.audit.HybridSearchTools;
import org.example.agent.tool.audit.ReturnAuditTools;
import org.example.agent.tool.audit.ReturnOrderTools;
import org.example.agent.tool.audit.ReturnRuleKnowledgeTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 退货审核 Agent 服务 — 基于 ReAct 架构
 *
 * 架构思路：
 * - 单 ReactAgent 持有全部工具，自主完成 Observe→Decide→Act→Observe 循环
 * - 通过 prompt 内置短路逻辑和优先级框架，替代外部的 Plan-Execute 编排
 * - Plan-Execute 的设计思路已总结至 rag-test/docs/plan_execute_patterns.md
 */
@Service
public class ReturnAgentService {

    private static final Logger logger = LoggerFactory.getLogger(ReturnAgentService.class);

    @Autowired
    private ReturnOrderTools returnOrderTools;

    @Autowired
    private ReturnAuditTools returnAuditTools;

    @Autowired
    private DateTimeCalculateTools dateTimeCalculateTools;

    @Autowired
    private ReturnRuleKnowledgeTools returnRuleKnowledgeTools;

    @Autowired
    private ExactMatchTools exactMatchTools;

    @Autowired
    private HybridSearchTools hybridSearchTools;

    @Autowired
    private ReturnRuleAgentService returnRuleAgentService;

    /** 用户连续拒绝次数缓存 */
    private final ConcurrentHashMap<String, Integer> rejectionCountCache = new ConcurrentHashMap<>();

    // ==================== 主流程 ====================

    /**
     * 执行退货审核 — 单 ReactAgent ReAct 循环
     */
    public Optional<OverAllState> executeReturnAudit(DashScopeChatModel chatModel,
                                                      ToolCallback[] toolCallbacks,
                                                      Long applyId) throws GraphRunnerException {
        logger.info("[Audit-Start] applyId={}", applyId);
        long startTime = System.currentTimeMillis();

        ReactAgent auditAgent = ReactAgent.builder()
                .name("return_audit_agent")
                .description("退货审核专家：综合商品属性、收货时长、退货原因、用户历史判定退货申请")
                .model(chatModel)
                .systemPrompt(buildReActPrompt())
                .methodTools(new Object[]{returnOrderTools, returnAuditTools,
                        dateTimeCalculateTools, returnRuleKnowledgeTools,
                        exactMatchTools, hybridSearchTools, returnRuleAgentService})
                .outputKey("audit_result")
                .build();

        String taskPrompt = String.format(
                "请对退货申请 #%d 进行审核。先调用 getApplyDetail 了解情况，然后自主决定需要做哪些检查、以什么顺序做。",
                applyId);

        Optional<OverAllState> state = auditAgent.invoke(taskPrompt);
        long elapsed = System.currentTimeMillis() - startTime;

        // 性能指标采集
        logMetrics(applyId, state, elapsed);

        return state;
    }

    /** 采集并记录工具调用效率指标 */
    private void logMetrics(Long applyId, Optional<OverAllState> state, long elapsedMs) {
        if (state.isEmpty()) return;
        String report = extractAuditReport(state.get()).orElse("");

        // 统计报告中提到的维度检查
        int checkedDims = 0;
        int shortCircuited = 0;
        for (String dim : new String[]{"品类限制", "退货条件", "时间窗口", "升级风险", "用户历史"}) {
            if (report.contains(dim)) {
                if (report.contains("未检查") && report.contains(dim)) {
                    shortCircuited++;
                } else {
                    checkedDims++;
                }
            }
        }

        // 检测推断来源
        boolean usedFewShot = report.contains("[推断:语义映射]");
        boolean usedToolResult = report.contains("[推断:规则匹配]");

        boolean shortCircuit = shortCircuited > 0;
        int estimatedToolCalls = checkedDims + 2; // 维度检查 + getApplyDetail + getRejectCount

        logger.info("[Audit-Metrics] applyId={} elapsed={}ms tools≈{} checkedDims={} shortCircuited={} shortCircuit={} fewShot={}",
                applyId, elapsedMs, estimatedToolCalls, checkedDims, shortCircuited,
                shortCircuit, usedFewShot);
    }

    // ==================== 结果提取 ====================

    public Optional<String> extractAuditReport(OverAllState state) {
        logger.info("提取退货审核最终报告...");

        Optional<AssistantMessage> output = state.value("audit_result")
                .filter(AssistantMessage.class::isInstance)
                .map(AssistantMessage.class::cast);

        if (output.isPresent()) {
            String reportText = output.get().getText();
            logger.info("成功提取审核报告, 长度: {}", reportText.length());
            return Optional.of(reportText);
        }
        logger.warn("未提取到审核报告");
        return Optional.empty();
    }

    // ==================== 拒绝计数管理 ====================

    public void updateRejectionCount(String memberUsername, boolean passed) {
        if (passed) {
            rejectionCountCache.put(memberUsername, 0);
            logger.info("用户 {} 审核通过, 拒绝计数重置为0", memberUsername);
        } else {
            int newCount = rejectionCountCache.merge(memberUsername, 1, Integer::sum);
            logger.info("用户 {} 审核拒绝, 当前连续拒绝次数: {}", memberUsername, newCount);
        }
    }

    public int getRejectionCount(String memberUsername) {
        return rejectionCountCache.getOrDefault(memberUsername, 0);
    }

    @Autowired
    private org.example.util.PromptLoader promptLoader;

    // ==================== ReAct Prompt ====================

    private String buildReActPrompt() {
        return promptLoader.load("audit/return_audit.md");
    }
}
