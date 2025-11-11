package org.example.Fashion_Store.Ajax;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Fashion_Store.Jpas.ProductVariantJPA;

import org.example.Fashion_Store.Sevice.ProductService;
import org.example.Fashion_Store.Sevice.ProductVatiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/apiDetail")
public class DetailAjax {

    @Autowired
    ProductVatiantService productVatiantService;

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    private ProductService productService;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor

    public static class ProductVariantDetail {
        private int optionId;
        private int productId;
    }

    @PostMapping("/ProductVariantDetail")
    public ResponseEntity<List<Object[]>> addProductCart(@RequestBody ProductVariantDetail productVariantDetail) {
        System.out.println("Option ID: " + productVariantDetail.getOptionId());
        System.out.println("Product ID: " + productVariantDetail.getProductId());

        List<Object[]> productVariantDetailList = productVariantJPA.productDetail1(
                productVariantDetail.getOptionId(), productVariantDetail.getProductId());

        return ResponseEntity.ok().body(productVariantDetailList);
    }



}



