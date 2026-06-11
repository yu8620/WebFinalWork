package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.entity.PointRule;
import org.example.webfinalwork.entity.ShopItem;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.DashboardService;
import org.example.webfinalwork.service.OperationLogService;
import org.example.webfinalwork.service.PointService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequireAdmin
public class AdminPointController {

    @Autowired
    private PointService pointService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/point-rules")
    public String pointRules(Model model, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        model.addAttribute("activePage", "point-rules");
        model.addAttribute("pendingCount", dashboardService.pendingAccountAppeals(admin));
        model.addAttribute("rules", pointService.listRules());
        return "admin/point-rules";
    }

    @PostMapping("/point-rules/{id}")
    public String updateRule(@PathVariable Long id,
                             @RequestParam String ruleName,
                             @RequestParam Integer points,
                             @RequestParam(required = false) String description,
                             @RequestParam(defaultValue = "1") Integer enabled,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            PointRule rule = new PointRule();
            rule.setId(id);
            rule.setRuleName(ruleName.trim());
            rule.setPoints(points);
            rule.setDescription(description);
            rule.setEnabled(enabled);
            pointService.updateRule(rule);
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "point_rules",
                    id, "更新积分规则：" + ruleName, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "规则已更新");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/point-rules";
    }

    @GetMapping("/shop")
    public String shopItems(Model model, HttpSession session) {
        User admin = (User) session.getAttribute("user");
        model.addAttribute("activePage", "shop");
        model.addAttribute("pendingCount", dashboardService.pendingAccountAppeals(admin));
        model.addAttribute("items", pointService.listShopItemsForAdmin());
        return "admin/shop-items";
    }

    @PostMapping("/shop")
    public String createItem(@RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(defaultValue = "AVATAR_FRAME") String itemType,
                             @RequestParam(required = false) String effectKey,
                             @RequestParam Integer price,
                             @RequestParam(defaultValue = "-1") Integer stock,
                             @RequestParam(defaultValue = "0") Integer sortOrder,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        return saveItem(null, name, description, imageUrl, itemType, effectKey, price, stock, 1, sortOrder,
                session, request, redirectAttributes);
    }

    @PostMapping("/shop/{id}")
    public String updateItem(@PathVariable Long id,
                             @RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam(required = false) String imageUrl,
                             @RequestParam(defaultValue = "GENERIC") String itemType,
                             @RequestParam(required = false) String effectKey,
                             @RequestParam Integer price,
                             @RequestParam(defaultValue = "-1") Integer stock,
                             @RequestParam(defaultValue = "1") Integer status,
                             @RequestParam(defaultValue = "0") Integer sortOrder,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        return saveItem(id, name, description, imageUrl, itemType, effectKey, price, stock, status, sortOrder,
                session, request, redirectAttributes);
    }

    @PostMapping("/shop/{id}/toggle")
    public String toggleItem(@PathVariable Long id,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            pointService.toggleShopItem(id);
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "shop_items",
                    id, "切换商品上下架状态", IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "商品状态已更新");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/shop";
    }

    private String saveItem(Long id, String name, String description, String imageUrl,
                            String itemType, String effectKey,
                            Integer price, Integer stock, Integer status, Integer sortOrder,
                            HttpSession session, HttpServletRequest request,
                            RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            ShopItem item = new ShopItem();
            item.setId(id);
            item.setName(name.trim());
            item.setDescription(description);
            item.setImageUrl(imageUrl);
            item.setItemType(itemType);
            item.setEffectKey(effectKey);
            item.setPrice(price);
            item.setStock(stock);
            item.setStatus(status);
            item.setSortOrder(sortOrder);
            pointService.saveShopItem(item);
            operationLogService.log(admin.getId(), admin.getUsername(),
                    id == null ? "INSERT" : "UPDATE", "shop_items",
                    item.getId(), (id == null ? "新增" : "更新") + "商城商品：" + name,
                    IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", id == null ? "商品已添加" : "商品已更新");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/shop";
    }
}
