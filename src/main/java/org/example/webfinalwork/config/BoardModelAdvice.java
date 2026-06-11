package org.example.webfinalwork.config;



import org.example.webfinalwork.common.PostTags;

import org.example.webfinalwork.entity.Board;

import org.example.webfinalwork.service.BoardService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.ControllerAdvice;

import org.springframework.web.bind.annotation.ModelAttribute;



import java.util.List;



@ControllerAdvice

public class BoardModelAdvice {



    @Autowired

    private BoardService boardService;



    @ModelAttribute("navBoards")

    public List<Board> navBoards() {

        return boardService.findAll();

    }



    @ModelAttribute("postTags")

    public List<String> postTags() {

        return PostTags.ALL;

    }

}

