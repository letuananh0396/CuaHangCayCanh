package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepo;

    @GetMapping
    public String list(
            Model model,
            HttpSession session,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {

        if (keyword != null) session.setAttribute("keyword", keyword);
        else keyword = (String) session.getAttribute("keyword");

        if (minPrice != null) session.setAttribute("minPrice", minPrice);
        else minPrice = (Double) session.getAttribute("minPrice");

        if (maxPrice != null) session.setAttribute("maxPrice", maxPrice);
        else maxPrice = (Double) session.getAttribute("maxPrice");

        Sort sort = sortDir.equals("desc") ? Sort.by("id").descending() : Sort.by("id").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> pageProducts;

        boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
        boolean hasPriceRange = (minPrice != null && maxPrice != null);

        if (hasKeyword && hasPriceRange) {
            pageProducts = productRepo.findByTenContainingIgnoreCaseAndGiaBetween(keyword, minPrice, maxPrice, pageable);
        } else if (hasKeyword) {
            pageProducts = productRepo.findByTenContainingIgnoreCase(keyword, pageable);
        } else if (hasPriceRange) {
            pageProducts = productRepo.findByGiaBetween(minPrice, maxPrice, pageable);
        } else {
            pageProducts = productRepo.findAll(pageable);
        }

        model.addAttribute("products", pageProducts.getContent());
        model.addAttribute("currentPage", pageProducts.getNumber());
        model.addAttribute("totalPages", pageProducts.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "product";
    }


    @PostMapping("/save")
    public String save(Product p) {
        productRepo.save(p);
        return "redirect:/products";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        productRepo.deleteById(id);
        return "redirect:/products";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productRepo.findById(id).orElse(null));
        return "product_detail";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("product", productRepo.findById(id).orElse(new Product()));
        model.addAttribute("products", productRepo.findAll());
        return "product";
    }
}
