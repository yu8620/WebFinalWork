package org.example.webfinalwork.support;

import org.example.webfinalwork.service.BanAppealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
public class AdminPageHelper {

    @Autowired
    private BanAppealService banAppealService;

    public void addSidebarModel(Model model) {
        model.addAttribute("pendingCount", banAppealService.countPending());
    }

    public void addFilterModel(Model model, String keyword, String role, Integer status,
                               Long boardId, Integer auditStatus, String operationType, String tableName) {
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("status", status);
        model.addAttribute("boardId", boardId);
        model.addAttribute("auditStatus", auditStatus);
        model.addAttribute("operationType", operationType);
        model.addAttribute("tableName", tableName);
    }
}
