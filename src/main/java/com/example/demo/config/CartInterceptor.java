package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class CartInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

        HttpSession session = request.getSession(false);
        if (session != null && request.getRequestURI().contains("/cart")) {
            String productName = (String) session.getAttribute("lastAddedProduct");
            if (productName != null) {
                System.out.println("🛒 Người dùng vừa thêm sản phẩm: " + productName + " vào giỏ hàng.");
                session.removeAttribute("lastAddedProduct"); // xóa sau khi in log để không trùng
            }
        }

        return true;
    }
}
