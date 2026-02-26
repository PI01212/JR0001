// src/main/java/com/system/controller/PsychologicalReportController.java

package com.system.controller;

import com.system.AI.ai.AiCodeReportHelper;
import com.system.dto.PsychologicalReportRequest;
import com.system.utils.AliOssUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping("/report")
public class PsychologicalReportController {

    @Autowired
    private AiCodeReportHelper aiReportHelper;

    /**
     * 生成报告 HTML 并上传到 OSS，返回 HTML 片段 + OSS URL
     */
    @PostMapping("/generate")
    @ResponseBody
    public ResponseEntity<ReportResponse> generateReport(@Valid @RequestBody PsychologicalReportRequest request) {
        try {
            log.info("收到心理报告生成请求，用户: {}", request.getName());
            String reportHtml = aiReportHelper.generateReport(request);

            // 生成唯一文件名
            String objectName = "reports/" + UUID.randomUUID() + ".html";
            ByteArrayInputStream inputStream = new ByteArrayInputStream(reportHtml.getBytes(StandardCharsets.UTF_8));

            // 上传到 OSS
            String ossUrl = AliOssUtil.uploadFile(objectName, inputStream);

            return ResponseEntity.ok(new ReportResponse(reportHtml, ossUrl));
        } catch (Exception e) {
            log.error("生成或上传心理报告失败", e);
            return ResponseEntity.status(500).body(
                    new ReportResponse("<p>生成报告时发生错误，请稍后再试。</p>", null)
            );
        }
    }

    /**
     * 渲染完整报告页面（用于新窗口预览或打印）
     * 注意：此接口不上传 OSS，仅用于前端预览
     */
    @PostMapping("/preview")
    public String previewReport(@Valid @RequestBody PsychologicalReportRequest request, Model model) {
        try {
            log.info("渲染完整心理报告预览页，用户: {}", request.getName());
            String reportContent = aiReportHelper.generateReport(request);
            model.addAttribute("name", request.getName());
            model.addAttribute("reportContent", reportContent);
            model.addAttribute("generatedTime", LocalDateTime.now());
            return "report-preview"; // 对应 templates/report-preview.html
        } catch (Exception e) {
            log.error("渲染报告预览页失败", e);
            model.addAttribute("name", "匿名用户");
            model.addAttribute("reportContent", "<p>抱歉，报告生成失败。请返回重试。</p>");
            model.addAttribute("generatedTime", LocalDateTime.now());
            return "report-preview";
        }
    }

    // 响应 DTO：新增 ossUrl 字段
    public static class ReportResponse {
        private String reportHtml;
        private String ossUrl; // 新增：OSS 可访问链接

        public ReportResponse(String reportHtml, String ossUrl) {
            this.reportHtml = reportHtml;
            this.ossUrl = ossUrl;
        }

        // Getters and Setters
        public String getReportHtml() {
            return reportHtml;
        }

        public void setReportHtml(String reportHtml) {
            this.reportHtml = reportHtml;
        }

        public String getOssUrl() {
            return ossUrl;
        }

        public void setOssUrl(String ossUrl) {
            this.ossUrl = ossUrl;
        }
    }
}