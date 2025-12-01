package com.example.demo.controller;

import com.example.demo.model.CartItem;
import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
public class CartController {

    @ModelAttribute("cart")
    public List<CartItem> initCart() {
        return new ArrayList<>();
    }

    @Autowired
    private ProductRepository productRepo;

    // ✅ Xem giỏ hàng có phân trang
    @GetMapping
    public String viewCart(Model model,
                           @ModelAttribute("cart") List<CartItem> cart,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "5") int size) {

        int start = page * size;
        int end = Math.min(start + size, cart.size());

        List<CartItem> cartPage = new ArrayList<>();
        if (start <= end) {
            cartPage = cart.subList(start, end);
        }

        double tong = cart.stream().mapToDouble(CartItem::getThanhTien).sum();

        int totalPages = (int) Math.ceil((double) cart.size() / size);

        model.addAttribute("tongTien", tong);
        model.addAttribute("cartPage", cartPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        return "cart"; // cart.html
    }

    // Thêm sản phẩm vào giỏ
    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable Long id,
                            @ModelAttribute("cart") List<CartItem> cart,
                            jakarta.servlet.http.HttpSession session) {
        Product p = productRepo.findById(id).orElse(null);
        if (p != null) {
            Optional<CartItem> item = cart.stream()
                    .filter(c -> c.getProduct().getId().equals(id))
                    .findFirst();

            if (item.isPresent()) {
                item.get().setSoLuong(item.get().getSoLuong() + 1);
            } else {
                cart.add(new CartItem(p, 1));
            }

            session.setAttribute("lastAddedProduct", p.getTen());
        }
        return "redirect:/cart";
    }


    // Giảm số lượng
    @GetMapping("/minus/{id}")
    public String minus(@PathVariable Long id, @ModelAttribute("cart") List<CartItem> cart) {
        cart.removeIf(c -> {
            if (c.getProduct().getId().equals(id)) {
                c.setSoLuong(c.getSoLuong() - 1);
                return c.getSoLuong() <= 0;
            }
            return false;
        });
        return "redirect:/cart";
    }

    // Tăng số lượng
    @GetMapping("/plus/{id}")
    public String plus(@PathVariable Long id, @ModelAttribute("cart") List<CartItem> cart) {
        cart.forEach(c -> {
            if (c.getProduct().getId().equals(id)) {
                c.setSoLuong(c.getSoLuong() + 1);
            }
        });
        return "redirect:/cart";
    }

    // Xóa sản phẩm
    @GetMapping("/remove/{id}")
    public String remove(@PathVariable Long id, @ModelAttribute("cart") List<CartItem> cart) {
        cart.removeIf(c -> c.getProduct().getId().equals(id));
        return "redirect:/cart";
    }
}
