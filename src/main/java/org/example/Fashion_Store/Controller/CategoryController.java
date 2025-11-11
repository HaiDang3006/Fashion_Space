package org.example.Fashion_Store.Controller;

import jakarta.validation.Valid;
import org.example.Fashion_Store.Beans.CategoryBeans;
import org.example.Fashion_Store.Jpas.CategoryJPA;
import org.example.Fashion_Store.Model.Category;
import org.example.Fashion_Store.Sevice.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

@Controller
public class CategoryController {

    @Autowired
    CategoryJPA categoryJPA;

    @Autowired
    CategoryService categoryService;

    @GetMapping("/Admin/category")
    public String listCategory(Model model,
                               @RequestParam(defaultValue = "0") int page,  // Trang mặc định = 0
                               @RequestParam(defaultValue = "10") int size) { // Số item trên mỗi trang
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categoryPage = categoryService.getAllCategories(pageable);

        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", categoryPage.getTotalPages());
        model.addAttribute("view", "Admin/Category/listCate");

        return "Admin/Admin";
    }

    // sử dụng 2 đường dẫn để sài chung form
    @GetMapping({"/Admin/addCategory", "/Admin/editCategory/{id}"})
    public String showForm(@PathVariable(required = false) Integer id, Model model) { // required = false là không bắt buộc phải có id
        CategoryBeans categoryBeans;
        // nếu có id thì nó là cập nhật
        if(id != null){
            Category category = categoryService.getCategoryById(id);// tìm category theo id
            // nếu null là có lỗi, trả về giao diện list
            if(category == null){
//                model.addAttribute("view", "Admin/Category/listCate.html");
//                return "Admin/Admin";
                return "redirect:/Admin/category";
            }
            // tạo mới 1 categoryBeans để set thông tin của category vào
            categoryBeans = new CategoryBeans();
            categoryBeans.setId(category.getId());
            categoryBeans.setName(category.getName());
            categoryBeans.setActived(category.isActived());
        }else{
            categoryBeans = new CategoryBeans();
            categoryBeans.setId(0); // rán id bằng 0 để phân biệt thêm hay cập nhật
        }
        model.addAttribute("category", categoryBeans);
        model.addAttribute("view", "Admin/Category/formCate");
        return "Admin/Admin";
    }


    @PostMapping({"/Admin/addCategory", "/Admin/editCategory"})
    public String addCategory(@Valid @ModelAttribute("category") CategoryBeans categoryBeans,
                              Errors errors,
                              Model model) {
        // kiểm tra lỗi của bean class
        if(errors.hasErrors()) {
            model.addAttribute("view", "Admin/Category/formCate");
            return "Admin/Admin";
        }

        String save = categoryService.saveCategory(categoryBeans);
        // kiểm tra nếu save có dữ liệu là có lỗi
        if(save != null) {
            model.addAttribute("error", save);
            model.addAttribute("view", "Admin/Category/formCate");
            return "Admin/Admin";
        }

        return "redirect:/Admin/category";

    }

    @ModelAttribute("categoryActive")
    public String categoryActiveAttribute() {
        return "bg-orange-500 rounded-[5px]";
    }


}
