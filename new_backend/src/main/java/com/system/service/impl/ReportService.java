package com.system.service.impl;

import com.system.AI.ai.AiCodeReportHelper;
import com.system.dto.PsychologicalReportRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    @Autowired
    private AiCodeReportHelper aiReportHelper;

    public String generateFullReport(PsychologicalReportRequest request) {
        return aiReportHelper.generateReport(request);
    }
}