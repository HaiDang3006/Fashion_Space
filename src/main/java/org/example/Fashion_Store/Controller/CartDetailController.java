package org.example.Fashion_Store.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.*;
import org.example.Fashion_Store.Sevice.UserSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class CartDetailController {

    @Autowired
    CartDetailJpa cartDetailJpa;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    OderJpa oderJpa;

    @Autowired
    OrderDetailJpa orderDetailJpa;

    @Autowired
    private UserSevice userSevice;

    @Autowired
    AddressJpa addressJpa;

    @Autowired
    ProductJPA productJPA;


    @PostMapping("/cartDetail/pay")
    public String A(@RequestParam(name = "cartDetailIds", required = false) List<String> cartCheckBoxList, Model model) {
        Optional<User> userId = userSevice.getUserFromCookie(request);

        if (userId.isEmpty()) {
            return "redirect:/login";
        }

        List<Order_detail> orderDetails = new ArrayList<>();
        List<Integer> idCart = new ArrayList<>();

        if (cartCheckBoxList != null && !cartCheckBoxList.isEmpty()) {
            for (String itemId : cartCheckBoxList) {
                Cart_Details cartDetails = cartDetailJpa.findById(Integer.parseInt(itemId)).orElse(null);

                if (cartDetails != null) {
                    idCart.add(cartDetails.getId());

                    Order_detail orderDetail = new Order_detail();

                    orderDetail.setColor(cartDetails.getProductVariant().getColor().getColor());
                    orderDetail.setPrice(cartDetails.getProductVariant().getPrice());
                    orderDetail.setQuantity(cartDetails.getQuantity());
                    orderDetail.setSize(cartDetails.getProductVariant().getSize().getSize());
                    orderDetail.setProductVariant(cartDetails.getProductVariant());

                    orderDetails.add(orderDetail);
                }
            }
        }

        model.addAttribute("addressByUser", addressJpa.findAddressByUser(userId.get().getId()));
        model.addAttribute("orderDetail", orderDetails);
        model.addAttribute("idCartDelete", idCart);

        return "Client/Pay";
    }


    @GetMapping("/deleteOderOderDetail/{id}")
    public String delete(@PathVariable("id") int id, Model model) {

        List<Order_detail> xiList = orderDetailJpa.finAllByOrder(id);

        for (Order_detail item : xiList) {
            orderDetailJpa.delete(item);
        }

        oderJpa.deleteById(id);

        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String cart(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size,Model model, HttpServletRequest request){

        // lấy thông tin user từ cookie
        Optional<User> user = userSevice.getUserFromCookie(request);
        if(user.isPresent()){
            model.addAttribute("cart",cartDetailJpa.findCartDetailsByUserAndProduct(user.get().getId()));  // nếu có user từ cookie th hiển thị danh sách cart
        }else {
           return "redirect:/login";
        }

        List<Object[]> findAllOrder = cartDetailJpa.finAllProductByOrder(user.get().getId()); // lấy tòn bộ hóa đơn của 1 user

        List<Object[]> findAllOrderDetail = new ArrayList<>();

        for (Object[] index : findAllOrder) {
            int orderId = (int) index[0];
            List<Object[]> a = cartDetailJpa.findAllOrderDetail(orderId);
            findAllOrderDetail.addAll(a);
        }

        model.addAttribute("findAllOrder", findAllOrder );
        model.addAttribute("findAllOrderDetail", findAllOrderDetail);

        Pageable pageable = PageRequest.of(page, size);
        Page<Object[]> products =  productJPA.listProductViewClientCart(pageable);

        model.addAttribute("products",products.getContent());

        model.addAttribute("view", "Client/Cart");

        return "Client/index";
    }

}

