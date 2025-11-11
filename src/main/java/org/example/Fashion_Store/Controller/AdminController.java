package org.example.Fashion_Store.Controller;

import org.example.Fashion_Store.Jpas.OderJpa;
import org.example.Fashion_Store.Model.Order;
import org.example.Fashion_Store.Sevice.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class AdminController {

    @Autowired
    OderJpa orderJPA;

    @Autowired
    AdminService adminService;

    @GetMapping("/Admin")
    public String index(@RequestParam(name = "firstDate", defaultValue = "") String firstDate,
                        @RequestParam(name = "lastDate", defaultValue = "") String lastDate,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        Model model) {
        // biểu đồ đường
        List<Object[]> lineChart = adminService.lineChart(firstDate, lastDate);
        model.addAttribute("lineChart", lineChart); // để dữ liệu vào biểu đồ đường

        // sản phẩm bán chạy nhất
        List<Object[]> bestSaler = adminService.bestSaler();
        model.addAttribute("bestSaler", bestSaler); // đổ dữ liệu 2 sản phẩm bấn chạy nhất

        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> findAllOrder = orderJPA.findAllOrder(pageable); // lấy danh sách các hóa đơn
        model.addAttribute("findAllOrder", findAllOrder); // đổ dữ liệu cho bảng hóa đơn
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", page);
        model.addAttribute("totalPages", findAllOrder.getTotalPages());

        model.addAttribute("slKhachHang", orderJPA.quantityClient()); // đổ dữ liệu tổng số lượng khách hàng
        model.addAttribute("slSanPham", orderJPA.quantityProduct()); // đổ dữ liệu tổng số lượng sản phẩm
        model.addAttribute("doanhThuThangHienTai", orderJPA.revenueThisMonth()); // đổ dữ liệu cho doanh thu theo tháng
        model.addAttribute("tongDoanhThu", orderJPA.revenueTotal()); // đổ dữ liệu cho tổng doanh thu
        model.addAttribute("productFavourites", orderJPA.productFavourites()); // đổ dữ liệu cho biểu đồ tròn

        model.addAttribute("firstDate", firstDate);
        model.addAttribute("lastDate", lastDate);

        model.addAttribute("view", "Admin/Dasboard/dashboard");
        return "Admin/Admin";
    }



    @GetMapping("/Admin/confirm/{id}")
    public String confirm(@PathVariable("id") int id, Model model) {
        Order order = orderJPA.findById(id).get();
        if(order==null){
            return "redirect:/Admin/orderDetail/"+id;
        }
        if(order.getPayments_status().equalsIgnoreCase("Wait")){
            order.setPayments_status("Confirm");
            orderJPA.save(order);
        }
        return "redirect:/Admin";
    }

    @GetMapping("/Admin/fail/{id}")
    public String fail(@PathVariable("id") int id, Model model) {
        Order order = orderJPA.findById(id).get();
        if(order==null){
            return "redirect:/Admin/orderDetail/"+id;
        }
//        if(order.getPayments_status().equalsIgnoreCase("Wait")){
            order.setPayments_status("Fail");
            orderJPA.save(order);
//        }
        return "redirect:/Admin";
    }

    @ModelAttribute("dataActive")
    public String categoryActiveAttribute() {
        return "bg-orange-500 rounded-[5px]";
    }
}
