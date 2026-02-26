// src/main/java/com/system/AI/ai/AiCodeReportHelper.java
package com.system.AI.ai;


import com.system.dto.PsychologicalReportRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

@Service
public class AiCodeReportHelper {

    private static final Logger log = LoggerFactory.getLogger(AiCodeReportHelper.class);

    @Resource
    private ChatLanguageModel myQwenChatModel;

    // 专用于生成心理测评报告的 System Message
    private static final SystemMessage REPORT_SYSTEM_MESSAGE = SystemMessage.from("""
            你是一位专业的学校心理咨询师，正在为一名学生生成一份个性化心理健康评估报告。
            
            【任务】
            根据用户提供的自评数据，生成一份结构清晰、温暖专业的心理报告。
            
            【内容要求】
            1. 报告必须包含三个部分：
               - 【整体状态评估】：综合描述当前心理状态
               - 【具体问题分析】：结合焦虑、抑郁、睡眠等维度分析
               - 【行动建议】：提供 2~3 条具体、可操作的生活建议
            2. 语言风格：亲切、支持性、非评判，使用“你”来称呼学生
            3. 禁止行为：
               - 不得进行医学诊断（如“你患有抑郁症”）
               - 不得使用恐吓性语言
               - 不得推荐药物或替代专业治疗
            4. 格式要求：
               - 使用中文自然段落
               - 可使用 <h3>、<p>、<ul>、<li>、<strong> 等简单 HTML 标签增强可读性
               - 不要使用 Markdown（如 **、*、#）、表格、代码块、表情符号
            5. 结尾：给予鼓励和支持，强调“寻求专业帮助是勇敢的表现”
            
            请直接输出报告正文，不要包含标题、前缀（如“报告如下：”）或免责声明。
            """);

    // 清理规则（比聊天更宽松，允许简单 HTML）
    private static final Pattern MULTIPLE_NEWLINES = Pattern.compile("\\n{3,}");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s{2,}");
    private static final Pattern DISALLOWED_MARKDOWN = Pattern.compile("[*_`#@✅⚠️?➡️•▪▶➤⦿\\[\\]|]");
    private static final Pattern MULTIPLE_PUNCTUATION = Pattern.compile("([。！？.,!?])\\1+");

    /**
     * 同步生成心理测评报告（完整 HTML 片段）
     */
    public String generateReport(PsychologicalReportRequest request) {
        if (request == null) {
            log.warn("收到空的心理报告请求");
            return getFallbackReport();
        }

        try {
            long startTime = System.currentTimeMillis();
            String userPrompt = buildUserPrompt(request);
            UserMessage userMessage = UserMessage.from(userPrompt);

            Response<AiMessage> response = myQwenChatModel.generate(REPORT_SYSTEM_MESSAGE, userMessage);
            String rawResponse = response.content().text();

            String cleanedResponse = cleanReportContent(rawResponse);
            log.info("心理报告生成成功 - 耗时: {}ms", System.currentTimeMillis() - startTime);
            return cleanedResponse;

        } catch (Exception e) {
            log.error("生成心理报告失败", e);
            return getFallbackReport();
        }
    }

    private String buildUserPrompt(PsychologicalReportRequest req) {
        return String.format("""
                姓名：%s
                年龄：%d 岁
                性别：%s
                焦虑程度（1-5分，5=最严重）：%d
                抑郁倾向（1-5分，5=最严重）：%d
                睡眠质量（1-5分，1=极差，5=很好）：%d
                主要压力源：%s
                补充说明：%s
                """,
                req.getName(),
                req.getAge(),
                formatGender(req.getGender()),
                req.getAnxietyLevel(),
                req.getDepressionLevel(),
                req.getSleepQuality(),
                StringUtils.hasText(req.getStressSource()) ? req.getStressSource() : "未提供",
                StringUtils.hasText(req.getAdditionalNotes()) ? req.getAdditionalNotes() : "无"
        );
    }

    private String formatGender(String gender) {
        if ("male".equalsIgnoreCase(gender)) return "男性";
        if ("female".equalsIgnoreCase(gender)) return "女性";
        return "其他";
    }

    private String cleanReportContent(String raw) {
        if (!StringUtils.hasText(raw)) {
            return getFallbackReport();
        }

        String cleaned = raw;

        // 移除 Markdown 和特殊符号（但保留 HTML 标签如 <p>, <h3>）
        cleaned = DISALLOWED_MARKDOWN.matcher(cleaned).replaceAll("");

        // 规范换行和空格
        cleaned = MULTIPLE_NEWLINES.matcher(cleaned).replaceAll("\n\n");
        cleaned = MULTIPLE_SPACES.matcher(cleaned).replaceAll(" ");
        cleaned = cleaned.replaceAll("(?m)^\\s+", "").replaceAll("(?m)\\s+$", "");

        // 修复重复标点
        cleaned = MULTIPLE_PUNCTUATION.matcher(cleaned).replaceAll("$1");

        // 限制长度（报告不宜过长）
        cleaned = limitLength(cleaned, 3000);

        return cleaned.trim();
    }

    private String limitLength(String text, int maxLength) {
        if (text.length() <= maxLength) return text;
        // 尽量在句号处截断
        int cut = Math.max(
                Math.max(text.lastIndexOf('。', maxLength), text.lastIndexOf('！', maxLength)),
                text.lastIndexOf('？', maxLength)
        );
        if (cut == -1) cut = maxLength;
        return text.substring(0, cut + 1) + "\n\n<p><em>（报告内容已根据系统要求适当精简）</em></p>";
    }

    private String getFallbackReport() {
        return """
                <p>你好！感谢你完成心理自评。</p>
                
                <h3>【整体状态评估】</h3>
                <p>你目前可能正经历一些情绪波动或压力，这是成长过程中常见的体验。</p>
                
                <h3>【行动建议】</h3>
                <ul>
                    <li>每天花5分钟记录让你感到平静或开心的小事</li>
                    <li>尝试与信任的朋友或老师聊聊你的感受</li>
                    <li>保证规律作息，尤其重视睡眠</li>
                </ul>
                
                <p>如果你希望获得更深入的支持，欢迎预约学校心理中心的专业咨询。你值得被倾听，也值得拥有内心的安宁。</p>
                """;
    }
}