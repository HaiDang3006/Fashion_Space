package org.example.Fashion_Store.Ajax;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Fashion_Store.Sevice.PayService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/apiPay")
public class PayAjax {

    @Autowired
    PayService payService;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Pay {
        private String transactionCode;
        private float price;
        private String payDate;
        private String bankCode;
        private String reponseCode;
        private int orderId;
        private String cartIdDelete;
    }


    @PostMapping("/vietQr")
    public ResponseEntity<String> pay(@RequestBody Pay payRequest) {


     boolean check = payService.savePayments(payRequest.transactionCode, payRequest.reponseCode,
                                             payRequest.bankCode, payRequest.price, payRequest.orderId);
       payService.deleteCartDetail(payRequest.cartIdDelete);

        return ResponseEntity.ok(check ? "true" : "false");
    }

}
