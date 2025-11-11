package org.example.Fashion_Store.Controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.Fashion_Store.Beans.SeachClientBeans;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.Category;
import org.example.Fashion_Store.Model.User;
import org.example.Fashion_Store.Sevice.ProductService;
import org.example.Fashion_Store.Sevice.UserSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    ProductJPA productJPA;

    @Autowired
    ProductService productService;

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    CartDetailJpa cartDetailJpa;

    @Autowired
    private UserSevice userSevice;

    @Autowired
    private CategoryJPA categoryJPA;

    @Autowired
    HttpServletRequest request;

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size,
                       SeachClientBeans searchClientBean,
                       Model model,
                       HttpServletRequest request) {

        Map<String, Object> data = productService.getHomeData(page, size, searchClientBean, request);


        var productsPage = (org.springframework.data.domain.Page<Object[]>) data.get("products");

        model.addAttribute("products", productsPage.getContent());
        model.addAttribute("categoryList", data.get("categoryList"));
        model.addAttribute("size", data.get("sizes"));
        model.addAttribute("color", data.get("colors"));
        model.addAttribute("tabHeader", false   );
        model.addAttribute("categories", data.get("categories"));
        model.addAttribute("top8BestSellingProducts", data.get("top8BestSellingProducts"));

        model.addAttribute("searchClientBean", searchClientBean);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", productsPage.getTotalPages());
        model.addAttribute("view", "Client/home");
        System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        System.out.println(searchClientBean.getName());
        System.out.println(searchClientBean.getCategoryId());
        if((searchClientBean.getName() == null || searchClientBean.getName().isEmpty())
             && searchClientBean.getCategoryId() == 0
        ) {
            model.addAttribute("search", false);
        }else{
            model.addAttribute("search", true);
        }
        return "Client/index";
    }


    @ModelAttribute
    public void checkAdmin(Model model) {
        Optional<User> user = userSevice.getUserFromCookie(request);
        boolean isAdmin = user.isPresent() && user.get().getRole() == 0; // Admin là role = 0
        model.addAttribute("isAdmin", isAdmin); // Luôn có giá trị
    }




    @GetMapping("/pay")
    public String Pay(Model model){
        model.addAttribute("view", "Client/Pay");
        return "Client/index";
    }

    @GetMapping("/favourite")
    public String favourite(Model model){
        model.addAttribute("view", "Client/favourite");
        return "Client/index";
    }

    @GetMapping("/detail/{id}")
    public String detail(Model model, @Valid @PathVariable(required = false) Integer id){

        model.addAttribute("productDetail", productVariantJPA.productDetail(id));

        List<Object[]> productVariantSize = productVariantJPA.productVariantSize(id);

        model.addAttribute("productVariantSize", productVariantSize);

        List<Object[]> productVariantColor = productVariantJPA.productVariantColor1(id);

        model.addAttribute("productVariantColor", productVariantColor);

        model.addAttribute("productVariant", productVariantJPA.productVartantImage(id));

        Optional<Category> idCate = categoryJPA.findByProductId(id);

        List<Object[]> productByCate = productJPA.listProductBycate(idCate.get().getId());

        model.addAttribute("productByCate", productByCate);

        model.addAttribute("view", "Client/detail");

        return "Client/index";
    }

    @GetMapping("/home/category/{id}")
    public String homeCategory(Model model, @Valid @PathVariable(required = false) Integer id){

        List<Object[]> productByCate = productJPA.listProductBycate(id);
        Optional<Category> cateName = categoryJPA.findById(id);
        List<Category> categoryList = categoryJPA.findAll();
        model.addAttribute("tabHeader",false);

        model.addAttribute("categoryList",categoryList);
        model.addAttribute("productByCate",productByCate);
        model.addAttribute("cateName", cateName.get());
        model.addAttribute("view", "Client/homeCategory");
        model.addAttribute("viewComponent", "Client/Components/DetailCategory/DetailCategory");
        return "Client/index";
    }

    @GetMapping("/home/best-saller")
    public String BestSaller(Model model) {


        List<Object[]> products = productJPA.findTop28BestSellingProducts();

        model.addAttribute("products", products);
        model.addAttribute("tabHeader", true);
        model.addAttribute("totalPages", 3);
        model.addAttribute("view", "Client/homeCategory");
        model.addAttribute("viewComponent", "Client/Components/Home/DefaultProduct");

        return "Client/index";
    }

    @GetMapping("/home/product-all")
    public String product(Model model, @RequestParam(defaultValue = "0") int page) {

        int size = 20;
        int offset = page * size;

        List<Object[]> products = productJPA.findAllProductsPaginatedRandom(offset, size);
        int totalItems = productJPA.countAllActiveProducts(); // tổng sản phẩm
        int totalPages = (int) Math.ceil((double) totalItems / size); // tính số trang

        model.addAttribute("products", products);
        model.addAttribute("tabHeader", true);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", page);
        model.addAttribute("view", "Client/homeCategory");
        model.addAttribute("viewComponent", "Client/Components/Home/DefaultProduct");

        return "Client/index";
    }




//    @GetMapping("/home/product-all")
//    public String allProduct(Model model,@RequestParam(defaultValue = "0") int page
//                            ){
//        int size = 20;
//        int offset = page * size;
//
//        model.addAttribute("products",productJPA.findAllProductsPaginatedRandom(offset, size));
//
//        model.addAttribute("view", "/Client/homeCategory.html");
//        model.addAttribute("viewComponent", "/Client/Components/DetailCategory/DetailCategory.html");
//        return "/Client/index.html";
//    }

    @ModelAttribute
    public void userName(Model model) {
        Optional<User> userName = userSevice.getUserFromCookie(request);
        if (userName.isPresent()) {
            model.addAttribute("userName", userName.get().getFullname());
        } else {
            model.addAttribute("userName", null);
        }

        List<Object[]> categoryObject = categoryJPA.top4CategoryBySales();

        List<Category> categoryList = categoryObject.stream().map(item -> {
            Category c = new Category();
            c.setId((Integer) item[0]);
            c.setName((String) item[1]);
            c.setImage((String) item[2]);
            c.setActived((Boolean) item[3]);
            return c;
        }).collect(Collectors.toList());

        model.addAttribute("cateTab", categoryList);

    }


}
