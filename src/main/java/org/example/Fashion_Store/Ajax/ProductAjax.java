package org.example.Fashion_Store.Ajax;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Fashion_Store.Jpas.ImageJpa;
import org.example.Fashion_Store.Model.Image;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/apiProduct")
public class ProductAjax {

    @Autowired
    ImageJpa imageJpa;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductRequest {
        private int idImage;
    }




    @PostMapping("/image/delete")
    public void deleteImage(@RequestBody ProductRequest productRequest) {

        Image image = imageJpa.findById(productRequest.getIdImage()).orElse(null);

        if(image == null) {
            System.out.println("aaaaaaaaaaaaaaaaaaaaaaaaaaaa Lỗiiii");
        }

        imageJpa.deleteById(productRequest.getIdImage());
    }

}
