package org.example.webfinalwork.controller.admin;

import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.service.AdminService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/logs")
@RequireAdmin
public class AdminLogController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String logList(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String operationType,
                          @RequestParam(required = false) String tableName,
                          Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "logs");
        model.addAttribute("logPage", adminService.findLogsPaged(page, keyword, operationType, tableName));
        adminPageHelper.addFilterModel(model, keyword, null, null, null, null, operationType, tableName);
        return "admin/logs";
    }
}
