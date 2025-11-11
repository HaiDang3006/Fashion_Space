package org.example.Fashion_Store.Sevice;

import org.example.Fashion_Store.Ajax.CartAjax;
import org.example.Fashion_Store.Jpas.CartDetailJpa;
import org.example.Fashion_Store.Jpas.ProductVariantJPA;
import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.Cart_Details;
import org.example.Fashion_Store.Model.ProductVariants;
import org.example.Fashion_Store.Model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    UserJPA userJPA;

    @Autowired
    CartDetailJpa detailJPA;


    @Transactional
    public void saveProduct(CartAjax.ProductCartRequest productCartRequest, int userId) {
        try{

            User user = userJPA.findById(userId).orElse(null);
            ProductVariants productVariants;
            Cart_Details cartDetails;
            productVariants = productVariantJPA.findProductVAriantByIdPorudtcAndIdColorAndIdSize(
                    productCartRequest.getProductId(), productCartRequest.getColorId(), productCartRequest.getSizeId());
            cartDetails = detailJPA.findCartByProductVariant(productVariants.getId(), userId);

            System.out.println("du leu" + cartDetails);

            if (cartDetails != null) {

                int quantity = cartDetails.getQuantity() + productCartRequest.getQuantity();

                cartDetails.setQuantity(quantity);

            } else {

                cartDetails = new Cart_Details();

                cartDetails.setProductVariant(productVariants);

                cartDetails.setQuantity(productCartRequest.getQuantity());

                cartDetails.setUser(user);
            }

            detailJPA.save(cartDetails);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void updateQuantity(CartAjax.ProductCartRequest productCartRequest, int userId) {
        try{
            Cart_Details cartDetails = detailJPA.findCartByProductVariant(productCartRequest.getProductVariantId(), userId);
            if(productCartRequest.getCheck() == 1){
                cartDetails.setQuantity(cartDetails.getQuantity() + 1);
            } else {
                cartDetails.setQuantity(cartDetails.getQuantity() - 1);
            }
            detailJPA.save(cartDetails);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProductCart(CartAjax.ProductCartRequest productCartRequest, int userId) {
        try {
            Cart_Details cartDetails = detailJPA.findById(productCartRequest.getCartId()).orElse(null);
            detailJPA.delete(cartDetails);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }



}
