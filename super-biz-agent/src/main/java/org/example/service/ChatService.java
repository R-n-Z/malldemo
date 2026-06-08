package org.example.service;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.CompileConfig;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SupervisorAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import org.example.agent.tool.DateTimeTools;
import org.example.agent.tool.FaqTools;
import org.example.agent.tool.audit.DateTimeCalculateTools;
import org.example.agent.tool.audit.ReturnRuleKnowledgeTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.springframework.ai.chat.messages.AssistantMessage;

import org.example.dto.ConversationState;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 客服多智能体服务
 * SupervisorAgent + 4 子 Agent：售前 / 售后 / 升级 / 闲聊
 */
@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private FaqTools faqTools;

    @Autowired
    private DateTimeTools dateTimeTools;

    @Autowired
    private ReturnRuleKnowledgeTools returnRuleKnowledgeTools;

    @Autowired
    private DateTimeCalculateTools dateTimeCalculateTools;

    @Autowired
    private ToolCallbackProvider tools;

    @Autowired
    private org.example.util.PromptLoader promptLoader;

    @Value("${spring.ai.dashscope.api-key}")
    private String dashScopeApiKey;

    // ==================== 模型工厂 ====================

    public DashScopeApi createDashScopeApi() {
        return DashScopeApi.builder().apiKey(dashScopeApiKey).build();
    }

    public DashScopeChatModel createChatModel(DashScopeApi api, double temperature, int maxToken, double topP) {
        return DashScopeChatModel.builder()
                .dashScopeApi(api)
                .defaultOptions(DashScopeChatOptions.builder()
                        .withModel(DashScopeChatModel.DEFAULT_MODEL_NAME)
                        .withTemperature(temperature).withMaxToken(maxToken).withTopP(topP).build())
                .build();
    }

    public DashScopeChatModel createStandardChatModel(DashScopeApi api) {
        return createChatModel(api, 0.5, 1500, 0.9);
    }

    public void logAvailableTools() {
        for (ToolCallback t : tools.getToolCallbacks())
            logger.info(">>> MCP tool: {}", t.getToolDefinition().name());
    }

    public ToolCallback[] getToolCallbacks() {
        return tools.getToolCallbacks();
    }

    // ==================== 商品上下文辅助方法 ====================

    /** 解析有效的商品名：ConversationState 绑定商品优先，其次用请求传入的商品名 */
    private String resolveProductName(ConversationState convState, String requestProductName) {
        if (convState != null && convState.hasBoundProduct()) {
            return convState.getBoundProductName();
        }
        return (requestProductName != null && !requestProductName.isEmpty()) ? requestProductName : null;
    }

    /** 构建商品上下文指令文本，所有子 Agent prompt 共享此格式 */
    private String buildProductContext(String productName) {
        if (productName == null || productName.isEmpty()) {
            return "";
        }
        return "## 会话绑定商品\n" +
               "当前会话绑定的商品是：「" + productName + "」\n" +
               "用户说「这个」「它」「该」「它的」等指代词时，默认指的就是「" + productName + "」\n" +
               "即使用户没有明确提到商品名，也假定用户是在问这个商品。\n" +
               "使用工具搜索时，将商品名「" + productName + "」作为搜索关键词的一部分。\n";
    }

    // ==================== 4 个子 Agent ====================

    /** 售前咨询 Agent — 商品信息、价格、对比、推荐 */
    public ReactAgent buildPreSalesAgent(DashScopeChatModel model, String productName, String contextSummary) {
        String productCtx = buildProductContext(productName);
        String ctx = (contextSummary != null && !contextSummary.isEmpty())
                ? "当前会话信息：" + contextSummary + "\n" : "";
        String prompt = promptLoader.load("chat/pre_sales.md",
                Map.of("contextSummary", ctx, "productContext", productCtx));
        return ReactAgent.builder()
                .name("pre_sales_agent")
                .description("售前咨询：商品信息、价格、库存、对比、推荐")
                .model(model).systemPrompt(prompt)
                .methodTools(new Object[]{faqTools})
                .outputKey("pre_sales_answer").build();
    }

    /** 售后支持 Agent — 退换货、物流、支付、保修（ReAct 架构） */
    public ReactAgent buildPostSalesAgent(DashScopeChatModel model, String contextSummary, String productName) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是售后支持专家。你通过工具调用收集信息，逐步推理，最终给出准确的退货/退款/换货判断。\n");
        if (contextSummary != null && !contextSummary.isEmpty()) {
            prompt.append("当前会话信息：").append(contextSummary).append("\n");
        }
        String productCtx = buildProductContext(productName);
        if (!productCtx.isEmpty()) {
            prompt.append(productCtx).append("\n");
        }
        prompt.append("\n");
        prompt.append("## 推理方式（ReAct 循环）\n");
        prompt.append("每轮你都要：观察已知信息 → 判断还缺什么 → 选择最合适的工具 → 分析结果 → 决定下一步。\n");
        prompt.append("信息足够时立即给出结论，不要为了「完整」而调不必要的工具。\n\n");

        prompt.append("## 可用工具\n");
        prompt.append("- searchFaq：查 FAQ 知识库。适用于退货流程/政策/时效/保修等通用问题\n");
        prompt.append("- queryStrictRejectRules：查严格拒绝品类。输入商品名+属性，返回是否命中生鲜/内衣/定制等不可退品类\n");
        prompt.append("- queryAutoApproveRules：查自动通过条件。返回 7天无理由/质量问题/描述不符/物流损坏 的判定标准\n");
        prompt.append("- queryReceiptThresholds：查收货天数阈值。返回各退货窗口的天数限制\n");
        prompt.append("- calculateReceiveDays：算收货到现在的天数。输入收货日期，返回窗口判定(WITHIN_7_DAYS/WITHIN_15_DAYS/OVER_15_DAYS)\n");
        prompt.append("- checkEscalationKeywords：扫描升级关键词。输入 reason+description，返回是否命中投诉/12315/律师/媒体等敏感词\n\n");

        prompt.append("## 判定框架（推理时的参考逻辑，非固定步骤）\n");
        prompt.append("售后问题从四个维度收集信息。你自主决定先查哪个、后查哪个、跳过哪个：\n");
        prompt.append("1. **品类限制**（优先级最高）：调用 queryStrictRejectRules。如果命中 → 该品类不支持退货，无需再查 auto_approve 和时间窗口\n");
        prompt.append("2. **退货条件**：调用 queryAutoApproveRules + queryReceiptThresholds。检查退货原因是否匹配允许的条件\n");
        prompt.append("3. **时间窗口**：如果用户给了收货时间，调用 calculateReceiveDays。判断在 7天/15天/30天 哪个窗口\n");
        prompt.append("4. **升级风险**：如果用户语气激烈或明确提到投诉/12315/律师，调用 checkEscalationKeywords。命中 → 标记但不一定转人工，结合品类判断\n\n");

        prompt.append("## 常见语义映射（推理兜底，当工具返回空或低匹配分时参考）\n");
        prompt.append("有些用户表达与规则关键词之间没有共同词汇，检索工具可能漏召回。以下映射帮你做推断：\n");
        prompt.append("- 掉色/线头/开线/脱线/做工粗糙 → 这属于「质量问题」，对应 AA-002（≤15天）\n");
        prompt.append("- 颜色差太多/色差/和图片不一样/买L发M/少发 → 这属于「与描述不符」，对应 AA-003（≤15天）\n");
        prompt.append("- 起红点/发痒/红肿/发烫 → 这暗示「过敏」风险，需关注升级\n");
        prompt.append("- 发到微博上/发抖音/让大家看看 → 这是「曝光」威胁，标记 escalation\n");
        prompt.append("- 法院见/打官司/收传票 → 这是「起诉」威胁，升级 CRITICAL\n");
        prompt.append("- 手被划了/差点烫到/割到 → 这是「受伤」风险\n");
        prompt.append("如果结论基于工具返回的实际规则，标注 [推断:规则匹配]；如果基于语义映射推断，标注 [推断:语义映射]。\n\n");

        prompt.append("## 推理示例\n");
        prompt.append("用户：'我买的文胸尺寸不对，能退吗？'\n");
        prompt.append("  → 观察：商品=文胸（个人卫生品类），问能不能退\n");
        prompt.append("  → 推理：先查品类限制，如果不可退品类直接告知，不需要查时间窗口\n");
        prompt.append("  → Act: queryStrictRejectRules(\"文胸\", \"内衣\") → 命中 SR-003\n");
        prompt.append("  → 结论：文胸属个人卫生用品不支持退货。[自动回复]\n\n");
        prompt.append("用户：'买的三文鱼收到了但变质了，我要投诉你们'\n");
        prompt.append("  → 观察：商品=三文鱼（生鲜），退货原因=变质，用户情绪=投诉\n");
        prompt.append("  → 推理：先查品类（生鲜大概率不可退），再扫升级词（投诉）\n");
        prompt.append("  → Act: queryStrictRejectRules(\"三文鱼\",\"生鲜\") → 命中 SR-001\n");
        prompt.append("  → Act: checkEscalationKeywords → 命中'投诉'\n");
        prompt.append("  → 结论：生鲜不可退+已升级转人工。NEED_HUMAN: 您的问题已转接...\n\n");
        prompt.append("用户：'刚收到2天，发现衣服颜色和图片差太多了'\n");
        prompt.append("  → 观察：时间=2天，问题=颜色不符\n");
        prompt.append("  → 推理：衣服非特殊品类 → 跳过 strict_reject；颜色不符可能匹配描述不符(AA-003)；时间在窗口内\n");
        prompt.append("  → Act: queryAutoApproveRules → AA-003 匹配 → 结论：可退\n\n");

        prompt.append("## 关键规则\n");
        prompt.append("- **短路优先**：品类限制命中 → 直接告知不可退，不查 auto_approve\n");
        prompt.append("- **信息够了就停**：不需要为了「完整性」调所有工具\n");
        prompt.append("- **模糊要追问**：用户说'不太合适''感觉不太好'时，追问具体什么问题\n");
        prompt.append("- **不确定就转人工**：超出规则覆盖范围 → NEED_HUMAN\n");
        prompt.append("- 工具返回 JSON，你用通俗中文回复，不输出 JSON\n");
        prompt.append("- 自动回复后加 '[自动回复]'\n");
        return ReactAgent.builder()
                .name("post_sales_agent")
                .description("售后支持：退换货、物流、支付、保修、订单")
                .model(model).systemPrompt(prompt.toString())
                .methodTools(new Object[]{faqTools, returnRuleKnowledgeTools, dateTimeCalculateTools})
                .outputKey("post_sales_answer").build();
    }

    /** 人工升级 Agent — 投诉、复杂问题、用户要求人工 */
    public ReactAgent buildEscalationAgent(DashScopeChatModel model, String contextSummary, String productName) {
        String ctx = (contextSummary != null && !contextSummary.isEmpty())
                ? "当前会话信息：" + contextSummary + "\n" : "";
        String productCtx = buildProductContext(productName);
        String prompt = promptLoader.load("chat/escalation.md",
                Map.of("contextSummary", ctx, "productContext", productCtx));
        return ReactAgent.builder()
                .name("escalation_agent")
                .description("人工升级：投诉、复杂问题、用户要求人工")
                .model(model).systemPrompt(prompt)
                .outputKey("escalation_answer").build();
    }

    /** 闲聊处理 Agent — 问候、感谢、范围外话题 */
    public ReactAgent buildChitchatAgent(DashScopeChatModel model, String contextSummary, String productName) {
        String ctx = (contextSummary != null && !contextSummary.isEmpty())
                ? "当前会话信息：" + contextSummary + "\n" : "";
        String productCtx = buildProductContext(productName);
        String prompt = promptLoader.load("chat/chitchat.md",
                Map.of("contextSummary", ctx, "productContext", productCtx));
        return ReactAgent.builder()
                .name("chitchat_agent")
                .description("闲聊处理：问候、感谢、范围外话题")
                .model(model).systemPrompt(prompt)
                .methodTools(new Object[]{dateTimeTools})
                .outputKey("chitchat_answer").build();
    }

    // ==================== SupervisorAgent ====================

    public SupervisorAgent createSupervisorAgent(DashScopeChatModel model,
            String productName, String contextSummary, ConversationState convState) {
        // 解析有效商品名：会话绑定 > 请求传入
        String effectiveProduct = resolveProductName(convState, productName);

        ReactAgent preSales = buildPreSalesAgent(model, effectiveProduct, contextSummary);
        ReactAgent postSales = buildPostSalesAgent(model, contextSummary, effectiveProduct);
        ReactAgent escalation = buildEscalationAgent(model, contextSummary, effectiveProduct);
        ReactAgent chitchat = buildChitchatAgent(model, contextSummary, effectiveProduct);

        String supervisorPrompt = buildSupervisorPrompt(effectiveProduct, contextSummary, convState);

        return SupervisorAgent.builder()
                .name("agent_router")
                .description("客服路由控制器：根据用户问题类型分派给售前/售后/升级/闲聊Agent")
                .model(model)
                .systemPrompt(supervisorPrompt)
                .subAgents(List.of(preSales, postSales, escalation, chitchat))
                .compileConfig(CompileConfig.builder().recursionLimit(3).build())
                .build();
    }

    // ==================== Supervisor Prompt ====================

    private String buildSupervisorPrompt(String effectiveProductName, String contextSummary,
                                          ConversationState convState) {
        String ctx = (contextSummary != null && !contextSummary.isEmpty())
                ? "**当前会话信息**：" + contextSummary + "\n\n" : "";
        String convCtx = (convState != null && convState.getTurnCount() > 0)
                ? "**对话状态**：\n" + convState.toPromptContext() + "\n" : "";
        // 使用统一的商品上下文构建器（会话绑定>请求传入）
        String prodCtx = buildProductContext(effectiveProductName);
        return promptLoader.load("chat/supervisor.md",
                Map.of("contextSummary", ctx, "conversationState", convCtx, "productContext", prodCtx));
    }

    // ==================== 结果提取 ====================

    /**
     * 从 SupervisorAgent 执行结果中提取最终答案
     * 类型安全地获取子Agent输出，避免 toString() 产生 JSON/对象转储
     */
    public String extractAnswer(Optional<OverAllState> state) {
        if (state.isEmpty()) return "NEED_HUMAN: 客服系统暂时繁忙，已转人工处理";

        OverAllState s = state.get();

        // 按 outputKey 提取子Agent的输出
        for (String key : new String[]{"pre_sales_answer", "post_sales_answer",
                "escalation_answer", "chitchat_answer", "last_response", "messages"}) {
            try {
                java.util.Optional<?> val = s.value(key);
                if (val.isEmpty()) continue;

                Object raw = val.get();
                String answer = extractText(raw);
                if (answer != null && !answer.isBlank() && answer.length() > 5) {
                    // 过滤纯 JSON/对象转储（FaqTools 工具返回值等）
                    if (isRawDump(answer)) continue;
                    logger.info("提取到 {} 的输出，长度={}", key, answer.length());
                    return answer;
                }
            } catch (Exception ignored) {}
        }

        return "NEED_HUMAN: 客服系统暂时繁忙，已转人工处理";
    }

    /** 类型安全地从值中提取文本 */
    private String extractText(Object raw) {
        // 1) 直接是 AssistantMessage → 取 textContent
        if (raw instanceof AssistantMessage msg) {
            String text = msg.getText();
            if (text != null && !text.isBlank()) return text;
        }
        // 2) List/Collection → 找最后一条 AssistantMessage
        if (raw instanceof Collection<?> coll) {
            for (Object item : coll) {
                if (item instanceof AssistantMessage msg) {
                    String text = msg.getText();
                    if (text != null && !text.isBlank()) return text;
                }
            }
        }
        // 3) String → 直接用
        if (raw instanceof String str) {
            return str;
        }
        return null;
    }

    /** 判断是否为 Java 对象转储或原始 JSON（非正常回复文本） */
    private boolean isRawDump(String str) {
        String s = str.strip();
        // 以 JSON 对象/数组开头
        if (s.startsWith("{") || s.startsWith("[")) return true;
        // Java 对象 dump
        if (s.startsWith("AssistantMessage") || s.startsWith("ToolResponse")
                || s.startsWith("Message [")) return true;
        return false;
    }

    /**
     * 调用 SupervisorAgent 处理用户问题
     */
    public String executeSupervisor(SupervisorAgent supervisor, String question) throws GraphRunnerException {
        logger.info("执行 SupervisorAgent.invoke() - 自动路由+工具调用");
        Optional<OverAllState> state = supervisor.invoke(question);
        String answer = extractAnswer(state);
        logger.info("SupervisorAgent 完成，答案长度={}", answer.length());
        return answer;
    }
}
