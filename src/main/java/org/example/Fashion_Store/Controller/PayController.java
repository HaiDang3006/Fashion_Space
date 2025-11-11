package org.example.Fashion_Store.Controller;


import org.example.Fashion_Store.Jpas.OderJpa;
import org.example.Fashion_Store.Model.Order;
import org.example.Fashion_Store.Sevice.PayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


import java.io.UnsupportedEncodingException;

@Controller
public class PayController {

    @Autowired
    PayService payService;

    @Autowired
    OderJpa oderJpa;


    @PostMapping("/submitOder")
    public String submitOder(@RequestParam(name = "address") String address,
                             @RequestParam(name = "total") int total,
                             @RequestParam(name = "idCartDelete") String idCart,
                             @RequestParam(name = "paymentMethod") String paymentMethod
    ) throws UnsupportedEncodingException {

        int orderId = payService.saveOrderAndOrderDetail(address, idCart);


        if (orderId > 0){
            Order order = oderJpa.findById(orderId).orElse(null);
            order.setPayments_status("Wait");
            oderJpa.save(order);
            payService.deleteCartDetail(idCart);
        }

        if (paymentMethod.equals("paymentVnpay")) {
            String vnpay = payService.getPay(total, orderId);
            return "redirect:" + vnpay;
        }


        return "redirect:/";
    }

    @PostMapping("/payCOD")
    public String payCDO(@RequestParam(name = "address") String address,
                         @RequestParam(name = "idCartDelete", defaultValue = "")  String idCart) {

        int orderId = payService.saveOrderAndOrderDetail(address, idCart);
        if(orderId > 0){
            Order order = oderJpa.findById(orderId).orElse(null);
            order.setPayments_status("Wait");
            oderJpa.save(order);
            payService.deleteCartDetail(idCart);
        }

        return "redirect:/cart";
    }

    @GetMapping("/paySuccess")
    public String paySuccess(@RequestParam(value = "vnp_Amount") int price,
                             @RequestParam(value = "vnp_TxnRef") String transactionCode,
                             @RequestParam(value = "vnp_BankCode") String bankCode,
                             @RequestParam(value = "vnp_BankTranNo", defaultValue = "") String transactionNo,
                             @RequestParam(value = "vnp_ResponseCode") String responseCode, Model model) {


        payService.savePayments(transactionCode, responseCode, bankCode, price, 0);

        model.addAttribute("transactionCode", transactionCode);
        model.addAttribute("bankCode", bankCode);
        model.addAttribute("transactionNo", transactionNo);
        model.addAttribute("price", price);

        return responseCode.equalsIgnoreCase("00") ? "Client/paySuccess" : "Client/payfail";
    }

}
