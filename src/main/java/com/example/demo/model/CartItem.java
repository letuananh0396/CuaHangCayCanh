package com.example.demo.model;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private Product product;
    private int soLuong;

    public double getThanhTien() {
        return product.getGia() * soLuong;
    }
}

