package org.example.webfinalwork.config;



import jakarta.servlet.http.HttpSession;

import org.example.webfinalwork.entity.User;

import org.example.webfinalwork.service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.ControllerAdvice;

import org.springframework.web.bind.annotation.ModelAttribute;



@ControllerAdvice

public class AdminModelAdvice {



    @Autowired

    private DashboardService dashboardService;



    @ModelAttribute("pendingAppealCount")

    public int pendingAppealCount(HttpSession session) {

        User user = session != null ? (User) session.getAttribute("user") : null;

        return dashboardService.pendingAccountAppeals(user);

    }



    @ModelAttribute("pendingBoardBanAppealCount")

    public int pendingBoardBanAppealCount(HttpSession session) {

        User user = session != null ? (User) session.getAttribute("user") : null;

        return dashboardService.pendingBoardBanAppeals(user);

    }



    @ModelAttribute("pendingAuditCount")

    public int pendingAuditCount(HttpSession session) {

        User user = session != null ? (User) session.getAttribute("user") : null;

        return dashboardService.pendingBoardAudit(user);

    }

}

