package org.example.webfinalwork.controller;

import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.service.StatisticsService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequireAdmin
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String adminHome(Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "index");
        model.addAttribute("userCount", userMapper.countAll());
        model.addAttribute("postCount", postMapper.countApproved());
        model.addAttribute("todayLogin", userMapper.countTodayLogin());
        model.addAttribute("userGrowthLabels", statisticsService.getUserGrowthLabels());
        model.addAttribute("userGrowthCounts", statisticsService.getUserGrowthCounts());
        model.addAttribute("boardChartData", statisticsService.getBoardChartData());
        return "admin/index";
    }
}
