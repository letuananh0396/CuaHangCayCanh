package com.example.demo.controller;

import com.example.demo.model.CartItem;
import com.example.demo.model.Invoice;
import com.example.demo.repository.InvoiceRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/invoice")
@RequiredArgsConstructor
@SessionAttributes("cart")
public class InvoiceController {

    private final InvoiceRepository invoiceRepo;

    // Form tạo hóa đơn
    @GetMapping("/form")
    public String showForm(Model model, @ModelAttribute("cart") List<CartItem> cart) {
        Invoice invoice = new Invoice();
        invoice.setNgayTao(LocalDateTime.now());

        double tongTien = cart.stream().mapToDouble(CartItem::getThanhTien).sum();
        invoice.setTongTien(tongTien);

        model.addAttribute("invoice", invoice);
        return "invoice/form";
    }

    // Lưu hóa đơn
    @PostMapping("/save")
    public String saveInvoice(@ModelAttribute("invoice") Invoice invoice,
                              @ModelAttribute("cart") List<CartItem> cart,
                              SessionStatus status) {

        double tongTien = cart.stream().mapToDouble(CartItem::getThanhTien).sum();
        invoice.setTongTien(tongTien);
        invoice.setNgayTao(LocalDateTime.now());

        invoiceRepo.save(invoice);
        status.setComplete();

        return "redirect:/invoice/list";
    }

    // ✅ Danh sách + tìm kiếm + phân trang + lọc theo khoảng ngày
    @GetMapping("/list")
    public String listInvoice(Model model,
                              @RequestParam(name = "keyword", required = false) String keyword,
                              @RequestParam(name = "startDate", required = false) String startDate,
                              @RequestParam(name = "endDate", required = false) String endDate,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Invoice> pageInvoices;

        if (startDate != null && !startDate.isEmpty() &&
                endDate != null && !endDate.isEmpty()) {

            // ✅ ép kiểu từ chuỗi sang LocalDateTime
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endDate).atTime(23, 59, 59);

            pageInvoices = invoiceRepo.findByNgayTaoBetween(start, end, pageable);
        }
        else if (keyword != null && !keyword.isEmpty()) {
            pageInvoices = invoiceRepo.findByTenNguoiDungContainingIgnoreCase(keyword, pageable);
        }
        else {
            pageInvoices = invoiceRepo.findAll(pageable);
        }

        model.addAttribute("invoices", pageInvoices.getContent());
        model.addAttribute("currentPage", pageInvoices.getNumber());
        model.addAttribute("totalPages", pageInvoices.getTotalPages());
        model.addAttribute("totalElements", pageInvoices.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "invoice/list";
    }


    // Xem chi tiết
    @GetMapping("/detail/{id}")
    public String detailInvoice(@PathVariable Long id, Model model) {
        Invoice invoice = invoiceRepo.findById(id).orElse(null);
        model.addAttribute("invoice", invoice);
        return "invoice/detail";
    }

    // Xóa
    @GetMapping("/delete/{id}")
    public String deleteInvoice(@PathVariable Long id) {
        invoiceRepo.deleteById(id);
        return "redirect:/invoice/list";
    }

    // ✅ Xuất hóa đơn PDF
    @GetMapping("/export/{id}")
    public void exportInvoice(@PathVariable Long id, HttpServletResponse response)
            throws IOException, DocumentException {

        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn!"));

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=invoice_" + id + ".pdf");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font fontTitle = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        document.add(new Paragraph("HOA DON BAN HANG", fontTitle));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("Ma hoa don: " + invoice.getId()));
        document.add(new Paragraph("Ten khach hang: " + invoice.getTenNguoiDung()));
        document.add(new Paragraph("Ngay tao: " + invoice.getNgayTao().toLocalDate()));
        document.add(new Paragraph("Tong tien: " + String.format("%,.0f đ", invoice.getTongTien())));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Cam on quy khach đa mua hang!"));

        document.close();
    }
}
