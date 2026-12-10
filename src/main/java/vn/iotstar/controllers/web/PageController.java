package vn.iotstar.controllers.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Các trang Thymeleaf. Trang chỉ là "khung" HTML; dữ liệu do JavaScript (jQuery AJAX) gọi REST / GraphQL rồi vẽ ra.
 * Trang quản trị dùng chung 1 template cho 2 chế độ: mode = rest | graphql (JS tự chọn API theo mode).
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/admin/rest/categories")
    public String restCategories(Model model) {
        return adminPage(model, "rest", "REST API + AJAX", "admin/category");
    }

    @GetMapping("/admin/graphql/categories")
    public String graphqlCategories(Model model) {
        return adminPage(model, "graphql", "GraphQL + AJAX", "admin/category");
    }

    @GetMapping("/admin/rest/products")
    public String restProducts(Model model) {
        return adminPage(model, "rest", "REST API + AJAX", "admin/product");
    }

    @GetMapping("/admin/graphql/products")
    public String graphqlProducts(Model model) {
        return adminPage(model, "graphql", "GraphQL + AJAX", "admin/product");
    }

    private String adminPage(Model model, String mode, String modeLabel, String view) {
        model.addAttribute("mode", mode);
        model.addAttribute("modeLabel", modeLabel);
        return view;
    }
}
