package org.example.webfinalwork.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BoardMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/boards")
@RequireAdmin
public class AdminBoardController {

    @Autowired
    private BoardService boardService;

    @Autowired
    private BoardMapper boardMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String boardList(Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "boards");
        List<Board> boards = boardService.findAll();
        List<Map<String, Object>> boardRows = new ArrayList<>();
        for (Board board : boards) {
            Map<String, Object> row = new HashMap<>();
            row.put("board", board);
            row.put("postCount", postMapper.countByBoardId(board.getId()));
            boardRows.add(row);
        }
        model.addAttribute("boardRows", boardRows);
        return "admin/boards";
    }

    @PostMapping
    public String createBoard(@RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam String ownerUsername,
                              HttpSession session,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            Board board = new Board();
            board.setName(name.trim());
            board.setDescription(description != null ? description.trim() : "");
            boardService.createBoardWithOwner(board, ownerUsername, admin);
            if (admin != null) {
                userService.logOperation(admin.getId(), admin.getUsername(), "INSERT", "boards",
                        board.getId(), "管理员创建板块：" + board.getName(), IpUtil.getClientIp(request));
            }
            redirectAttributes.addFlashAttribute("success", "板块创建成功");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/boards";
    }

    @PostMapping("/{id}/update")
    public String updateBoard(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam String ownerUsername,
                              HttpSession session,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            Board board = new Board();
            board.setId(id);
            board.setName(name.trim());
            board.setDescription(description != null ? description.trim() : "");
            boardService.updateBoardWithOwner(board, ownerUsername, admin);
            if (admin != null) {
                userService.logOperation(admin.getId(), admin.getUsername(), "UPDATE", "boards",
                        id, "管理员修改板块：" + board.getName(), IpUtil.getClientIp(request));
            }
            redirectAttributes.addFlashAttribute("success", "板块更新成功");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/boards";
    }

    @PostMapping("/{id}/delete")
    public String deleteBoard(@PathVariable Long id,
                              HttpSession session,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        Board board = boardMapper.findById(id);
        try {
            boardService.deleteBoard(id, postMapper.countByBoardId(id));
            if (admin != null && board != null) {
                userService.logOperation(admin.getId(), admin.getUsername(), "DELETE", "boards",
                        id, "管理员删除板块：" + board.getName(), IpUtil.getClientIp(request));
            }
            redirectAttributes.addFlashAttribute("success", "板块删除成功");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/boards";
    }
}
