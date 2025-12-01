package com.example.demo.controller;

import com.example.demo.repository.ProductRepository;
import com.example.demo.model.Product;
import com.example.demo.schedule.CartScheduler;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderController {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private CartScheduler cartScheduler;

    @GetMapping("/order")
    public String listSanPham(
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            HttpSession session) {

        if (keyword != null) session.setAttribute("keyword", keyword);
        if (minPrice != null) session.setAttribute("minPrice", minPrice);
        if (maxPrice != null) session.setAttribute("maxPrice", maxPrice);

        if (keyword == null) keyword = (String) session.getAttribute("keyword");
        if (minPrice == null) minPrice = (Double) session.getAttribute("minPrice");
        if (maxPrice == null) maxPrice = (Double) session.getAttribute("maxPrice");

        cartScheduler.notifyAccess("Truy cập trang Order");

        Pageable pageable = PageRequest.of(page, size);
        Page<Product> pageProducts;

        boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
        boolean hasMin = (minPrice != null);
        boolean hasMax = (maxPrice != null);

        if (hasKeyword && hasMin && hasMax) {
            pageProducts = productRepo.findByTenContainingIgnoreCaseAndGiaBetween(keyword, minPrice, maxPrice, pageable);
        } else if (hasKeyword && hasMin) {
            pageProducts = productRepo.findByTenContainingIgnoreCaseAndGiaGreaterThanEqual(keyword, minPrice, pageable);
        } else if (hasKeyword && hasMax) {
            pageProducts = productRepo.findByTenContainingIgnoreCaseAndGiaLessThanEqual(keyword, maxPrice, pageable);
        } else if (hasKeyword) {
            pageProducts = productRepo.findByTenContainingIgnoreCase(keyword, pageable);
        } else if (hasMin && hasMax) {
            pageProducts = productRepo.findByGiaBetween(minPrice, maxPrice, pageable);
        } else if (hasMin) {
            pageProducts = productRepo.findByGiaGreaterThanEqual(minPrice, pageable);
        } else if (hasMax) {
            pageProducts = productRepo.findByGiaLessThanEqual(maxPrice, pageable);
        } else {
            pageProducts = productRepo.findAll(pageable);
        }

        model.addAttribute("dsSanPham", pageProducts.getContent());
        model.addAttribute("currentPage", pageProducts.getNumber());
        model.addAttribute("totalPages", pageProducts.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "order";
    }
}
