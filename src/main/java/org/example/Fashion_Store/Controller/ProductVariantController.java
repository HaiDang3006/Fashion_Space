package org.example.Fashion_Store.Controller;

import jakarta.validation.Valid;
import org.example.Fashion_Store.Beans.ProductVariantBeans;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.Image;
import org.example.Fashion_Store.Model.ProductVariants;
import org.example.Fashion_Store.Sevice.ProductService;
import org.example.Fashion_Store.Sevice.ProductVatiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ProductVariantController {

    @Autowired
    SizeJPA sizeJPA;

    @Autowired
    ColorJpa colorJpa;

    @Autowired
    ImageJpa imageJpa;

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    ProductVatiantService productVatiantService;

    @Autowired
    private ProductService productService;

    // Danh sách biến thể
    @GetMapping("/Admin/productVariant/{id}")
    public String variant(@PathVariable("id") Integer id,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          Model model) {

        List<Object[]> results = productVariantJPA.selectTop1Id(id); // lấy thông tin sản phẩm và biến thể đầu tiên của sản phẩm
        model.addAttribute("results", results.get(0)); // lấy list đầu tiên

        Image image = imageJpa.findByProductIdTop1(id); // lấy hình ảnh đầu tiên của sản phẩm đó
        model.addAttribute("image", image.getImg());

        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> variantPage = productVariantJPA.selectAllVariant(id, pageable); // lấy list biến thể

        model.addAttribute("listVariant", variantPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", page);
        model.addAttribute("totalPages", variantPage.getTotalPages());
        model.addAttribute("view", "Admin/ProductVariant/listVariant");
        return "Admin/Admin";
    }

    // form thêm biến thể
    @GetMapping("/Admin/addVariant/{id}")
    public String showForm(Model model, @PathVariable("id") Integer id) {

        model.addAttribute("size", sizeJPA.findAll());
        model.addAttribute("color", colorJpa.findAll());

        ProductVariantBeans productVariantBeans = new ProductVariantBeans();
        productVariantBeans.setId(0);// để phân biệt nó là thêm mới
        productVariantBeans.setProductId(id);// lấy id của product để thêm 1 biến thể mới

        model.addAttribute("variantBeans", productVariantBeans);

        model.addAttribute("view", "Admin/ProductVariant/formVariant");
        return "Admin/Admin";
    }

    // form cập nhật
    @GetMapping("/Admin/editVariant/{productId}/{variantId}")
    public String showEditForm(Model model,
                               @PathVariable("productId") Integer productId,
                               @PathVariable("variantId") Integer variantId) {

        model.addAttribute("size", sizeJPA.findAll());
        model.addAttribute("color", colorJpa.findAll());
        // tìm productVariant theo id để chuyển lên form
        ProductVariants productVariants = productVariantJPA.findById(variantId).orElse(null);
        if(productVariants == null) {
            return "redirect:/Admin/productVariant/" + productId;
        }
        // tạo mới biến thể để chuyển dữ liệu từ entity sang bean đổ lên form
        ProductVariantBeans productVariantBeans = new ProductVariantBeans();
        productVariantBeans.setId(productVariants.getId());
        productVariantBeans.setProductId(productVariants.getProduct().getId());
        productVariantBeans.setPrice(productVariants.getPrice());
        productVariantBeans.setQuantity(productVariants.getQuantity());
        productVariantBeans.setActived(productVariants.isActived());
        productVariantBeans.setSize(productVariants.getSize().getId());
        productVariantBeans.setColor(productVariants.getColor().getId());

        model.addAttribute("variantBeans", productVariantBeans);
        model.addAttribute("view", "Admin/ProductVariant/formVariant");
        return "Admin/Admin";
    }

    // lưu thông tin
    @PostMapping({"/Admin/addVariant", "/Admin/editVariant"})
    public String addVariant(@Valid @ModelAttribute("variantBeans") ProductVariantBeans productVariantBeans,
                             Errors errors,
                             Model model) {
        model.addAttribute("size", sizeJPA.findAll());
        model.addAttribute("color", colorJpa.findAll());
        // kiểm tra nếu có lỗi ở bean class thì chủi
        if (errors.hasErrors()) {
            model.addAttribute("view", "Admin/ProductVariant/formVariant");
            return "Admin/Admin";
        }

        String addVariant = productVatiantService.saveProBean(productVariantBeans); // gọi hàm lưu biến thể
        // kiểm tra nếu khác null là có lỗi
        if (addVariant != null) {
            model.addAttribute("error", addVariant);
            model.addAttribute("view", "Admin/ProductVariant/formVariant");
            return "Admin/Admin";
        }
        // không có lỗi thì chuyển hướng về list
        return "redirect:/Admin/productVariant/" + productVariantBeans.getProductId();
    }

}
