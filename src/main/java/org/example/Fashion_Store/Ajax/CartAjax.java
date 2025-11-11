package org.example.Fashion_Store.Ajax;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Fashion_Store.Jpas.AddressJpa;
import org.example.Fashion_Store.Jpas.OderJpa;
import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.Address;
import org.example.Fashion_Store.Model.Order;
import org.example.Fashion_Store.Model.User;
import org.example.Fashion_Store.Sevice.CartService;
import org.example.Fashion_Store.Sevice.UserSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/apiCart")
public class CartAjax {

    @Autowired
    CartService cartService;

    @Autowired
    private UserSevice userSevice;

    @Autowired
    OderJpa oderJpa;

    @Autowired
    AddressJpa addressJpa;

    @Autowired
    UserJPA userJPA;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductCartRequest {
        private int productId;
        private int quantity;
        private int colorId;
        private int sizeId;
        private int check;
        private int productVariantId;
        private int cartId;
    }

    @PostMapping("/addProductCart")
    public ResponseEntity<String> addProductCart(@RequestBody ProductCartRequest productCartRequest,
                                                 HttpServletRequest request) {
        Optional<User> user = userSevice.getUserFromCookie(request);
        if (user.isPresent()) {
            cartService.saveProduct(productCartRequest, user.get().getId());
            return ResponseEntity.ok("success");
        }
        return ResponseEntity.ok("lỗi rồi má" + productCartRequest.getProductId());
    }


    @PostMapping("/updateQuantity")
    public ResponseEntity<String> updateQuantity(@RequestBody ProductCartRequest productCartRequest,
                                                 HttpServletRequest request) {

        Optional<User> user = userSevice.getUserFromCookie(request);

        if (user.isPresent()) {
            cartService.updateQuantity(productCartRequest, user.get().getId());
            return ResponseEntity.ok("UpdateQuantity Thành côngggggggggggggg");

        }

        return ResponseEntity.ok("UpdateQuantity thất baijiiiiiiiiii");
    }

    @PostMapping("/deleteProductCart")
    public ResponseEntity<String> deleteProductCart(@RequestBody ProductCartRequest productCartRequest,
                                                    HttpServletRequest request) {

        Optional<User> user = userSevice.getUserFromCookie(request);

        if (user.isPresent()) {
            cartService.deleteProductCart(productCartRequest, user.get().getId());
            return ResponseEntity.ok("Delete Thành côngggggggg");
        }

        return ResponseEntity.ok("Delete Thất Bạiiiiiiiiiiiii");
    }

    @PostMapping("/check")
    public ResponseEntity<String> d(@RequestParam(name = "id") int id) {

        Order order = oderJpa.findById(id).orElse(null);

        return ResponseEntity.ok(order.getPayments_status());
    }


    @PostMapping("/findAddressByUser")
    public ResponseEntity<List<Address>> ddswd(HttpServletRequest request) {

        Optional<User> userId = userSevice.getUserFromCookie(request);

        List<Address> addresses = addressJpa.findByUser(userId.get());

        return ResponseEntity.ok().body(addresses);
    }
}
