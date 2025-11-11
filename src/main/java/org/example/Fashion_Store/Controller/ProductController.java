package org.example.Fashion_Store.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.example.Fashion_Store.Beans.ProductBeans;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.Image;
import org.example.Fashion_Store.Model.Product;
import org.example.Fashion_Store.Model.ProductVariants;
import org.example.Fashion_Store.Sevice.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Optional;

@Controller
public class ProductController {

    @Autowired
    ImageJpa imageJpa;

    @Autowired
    SizeJPA sizeJPA;

    @Autowired
    ColorJpa colorJpa;

    @Autowired
    CategoryJPA categoryJPA;

    @Autowired
    ProductService productService;

    @Autowired
    ProductJPA productJPA;
    @Autowired
    private ProductVariantJPA productVariantJPA;

    // Danh sách sản phẩm
    @GetMapping("/Admin/product")
    public String index(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> productPage = productService.findAll(pageable);

        model.addAttribute("listProduct", productPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("view", "Admin/Product/listProduct");

        return "Admin/Admin";
    }

    // form thêm sản phẩm
    @GetMapping({"/Admin/addProduct", "/Admin/editProduct/{id}"})
    public String showForm(@PathVariable("id") Optional<Integer> id,
                           Model model) {
        ProductBeans productBeans = new ProductBeans();
        if (id.isPresent()) {
            Optional<Product> product = productJPA.findById(id.get());

            //tìm productVariants đầu tiên để rán tiếp vào productBeans
            ProductVariants productVariants = productVariantJPA.findProductVariantsByIdProduct(product.get().getId());

            if (productVariants == null) {
                return "redirect:/Admin/product";
            }

            if (product.isPresent()) {
                // lấy các trường dữ liệu cũ rán vào bean class
                productBeans.setId(id); // rán id để phân biệt thêm hay cập nhật
                productBeans.setName(product.get().getName());
                productBeans.setCategory(product.get().getCategory().getId());
                productBeans.setDescription(product.get().getDescription());
                productBeans.setActived(product.get().isActived());

                productBeans.setPrice(productVariants.getPrice());
                productBeans.setQuantity(productVariants.getQuantity());
                productBeans.setColor(productVariants.getColor().getId());
                productBeans.setSize(productVariants.getSize().getId());

                List<Image> images = imageJpa.findByProductId(id.get());
                model.addAttribute("images", images);
            }
        }

        model.addAttribute("products", productBeans);
        model.addAttribute("size", sizeJPA.findAll());
        model.addAttribute("color", colorJpa.findAll());
        model.addAttribute("categories", categoryJPA.findAll());
        model.addAttribute("view", "Admin/Product/formProduct");
        return "Admin/Admin";
    }

    @PostMapping({"/Admin/addProduct", "/Admin/editProduct"})
    public String addProduct(
            @Valid @ModelAttribute("products") ProductBeans productBeans,
            Errors errors,
            Model model,
            HttpServletRequest request) {

        model.addAttribute("size", sizeJPA.findAll());
        model.addAttribute("color", colorJpa.findAll());
        model.addAttribute("categories", categoryJPA.findAll());

        if(request.getRequestURI().contains("/Admin/editProduct")) {
            List<Image> images = imageJpa.findByProductId(productBeans.getId().get());
            model.addAttribute("images", images);
        }

        if (errors.hasErrors() || productBeans.validateImages() != null) {
            model.addAttribute("fileError", productBeans.validateImages());
            model.addAttribute("view", "Admin/Product/formProduct");
            return "Admin/Admin";
        }

        String addPro;
        if(productBeans.getId() != null) {
            addPro = productService.updateProduct(productBeans);// chỗ này thay bằng cập nhật nhưng chưa làm
        }else{
            addPro = productService.saveProduct(productBeans);
        }

        if (addPro != null) {
            model.addAttribute("error", addPro);
            model.addAttribute("view", "Admin/Product/formProduct");
            return "Admin/Admin";
        }

        return "redirect:/Admin/product";
    }

    @PostMapping("/Admin/image/delete")
    public String deleteImage(@RequestParam int idProduct,
                              @RequestParam int idImage,
                              Model model) {
        Image image = imageJpa.findById(idImage).orElse(null);
        if(image == null) {
            model.addAttribute("error", "Lỗi hình ảnh!!!");
            return "redirect:/Admin/editProduct{id}" + idProduct;
        }
        imageJpa.deleteById(idImage);
        return "redirect:/Admin/editProduct{id}" + idProduct;
    }

    @ModelAttribute("productActive")
    public String categoryActiveAttribute() {
        return "bg-orange-500 rounded-[5px]";
    }

}
