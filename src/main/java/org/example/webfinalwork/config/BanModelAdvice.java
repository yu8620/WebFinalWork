package org.example.webfinalwork.config;



import jakarta.servlet.http.HttpSession;

import org.example.webfinalwork.entity.User;

import org.example.webfinalwork.service.DashboardService;

import org.example.webfinalwork.service.UserSessionService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.ControllerAdvice;

import org.springframework.web.bind.annotation.ModelAttribute;



import java.util.List;



@ControllerAdvice

public class BanModelAdvice {



    @Autowired

    private UserSessionService userSessionService;



    @Autowired

    private DashboardService dashboardService;



    @ModelAttribute("userBanned")

    public boolean userBanned(HttpSession session) {

        return userSessionService.isBanned(userSessionService.getCurrentUser(session));

    }



    @ModelAttribute("banMessage")

    public String banMessage(HttpSession session) {

        if (!userBanned(session)) {

            return null;

        }

        return UserSessionService.BAN_BANNER_MESSAGE;

    }



    @ModelAttribute("boardBannedIds")

    public List<Long> boardBannedIds(HttpSession session) {

        User user = userSessionService.getCurrentUser(session);

        return dashboardService.bannedBoardIds(user);

    }

}

