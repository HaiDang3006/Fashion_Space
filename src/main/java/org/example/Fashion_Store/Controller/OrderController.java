package org.example.Fashion_Store.Controller;

import org.example.Fashion_Store.Jpas.OderJpa;
import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.Order;
import org.example.Fashion_Store.Model.User;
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

@Controller
public class OrderController {

    @Autowired
    OderJpa orderJPA;

    @Autowired
    UserJPA userJPA;

    @GetMapping("/cancelOrder")
    public String updateStatusOder(@RequestParam(name = "id") int id,
                                   @RequestParam(name = "status") String status, Model model) {


        Order order = orderJPA.findById(id).orElse(null);

        if (order != null) {
            if(order.getPayments_status().equals("Success")){
                model.addAttribute("messageError", "Đơn hàng đã được xác nhận không thể hủy");
            }
            order.setPayments_status(status);
            orderJPA.save(order);
        }

        return "redirect:/cart";
    }

    @GetMapping("/Admin/Manager-order")
    public String managerOrder( @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<User> list = userJPA.findAll(pageable);
        model.addAttribute("listUser", list);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", page);
        model.addAttribute("totalPages", list.getTotalPages());

        Page<Object[]> findAllOrder = orderJPA.findAllOrder(pageable); // lấy danh sách các hóa đơn
        model.addAttribute("findAllOrder", findAllOrder);

        model.addAttribute("view", "Admin/Order/listOrder");
        return "Admin/Admin";
    }


    @GetMapping("/Admin/orderDetail/{id}")
    public String orderDetail(@PathVariable("id") int id,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model) {
        Order order = orderJPA.findById(id).get();
        if(order==null){
            return "redirect:/Admin";
        }
        if(order.getPayments_status().equalsIgnoreCase("Wait")) {
            model.addAttribute("status", true);
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> findOrderDetailByOrderId = orderJPA.findOrderDetailByOrderId(id, pageable); // tìm order detail từ id order
        double sum = 0; // tạo biến để tính tổng tiền của hóa đơn
        // duyệt qua vòng lặp để nhân giá với số lượng r rán vào biến sum
        for (Object[] row : findOrderDetailByOrderId) {
            int quantity = (Integer) row[4];
            double price = (Double) row[5];
            sum += price * quantity;
        }
        model.addAttribute("id", id);
        model.addAttribute("sum", sum); // đổ tổng giá của hóa đơn
        model.addAttribute("findOrderDetailByOrderId", findOrderDetailByOrderId); // đổ thông tin của các sản phẩm trong hóa đơn
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", page);
        model.addAttribute("totalPages", findOrderDetailByOrderId.getTotalPages());
        model.addAttribute("view", "Admin/orderDetail");
        return "Admin/Admin";
    }

    @ModelAttribute("ordertActive")
    public String categoryActiveAttribute() {
        return "bg-orange-500 rounded-[5px]";
    }

}
