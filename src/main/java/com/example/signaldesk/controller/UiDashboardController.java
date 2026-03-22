package com.example.signaldesk.controller;

import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.service.DashboardService;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/ui/dashboard")
@RequiredArgsConstructor
public class UiDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public String dashboard(@RequestParam(required = false) @Nullable CaseStatus status, Model model) {
        model.addAttribute("cases", dashboardService.getQueueCases(status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", Arrays.asList(CaseStatus.values()));
        return "dashboard/index";
    }
}
