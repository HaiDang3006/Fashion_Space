package org.example.Fashion_Store.Sevice;

import org.example.Fashion_Store.Beans.ProductVariantBeans;
import org.example.Fashion_Store.Jpas.*;
import org.example.Fashion_Store.Model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductVatiantService {

    @Autowired
    ProductVariantJPA productVariantJPA;

    @Autowired
    ColorJpa colorJPA;

    @Autowired
    SizeJPA sizeJPA;

    @Autowired
    ProductJPA productJPA;

    @Transactional
    public String saveProBean(ProductVariantBeans productVariantBeans){
        try{
            ProductVariants productVariants;
            if(productVariantBeans.getId() > 0){
                // tìm danh sách biến thể bị trùng khi cập nhật
                List<ProductVariants> productVariantsList = productVariantJPA.findByIdAndProductIdAndSizeAndColor(
                        productVariantBeans.getProductId(),
                        productVariantBeans.getSize(),
                        productVariantBeans.getColor(),
                        productVariantBeans.getId());
                if(productVariantsList.size() > 0){
                    return "Sản phẩm đã tồn tại !!!";
                }
                // tìm biến thể để cập nhật
                productVariants = productVariantJPA.findById(productVariantBeans.getId()).orElse(null);
            }else{
                // tìm danh sách biến thể bị trùng khi thêm
                List<ProductVariants> productVariantsList = productVariantJPA.findByProductIdAndSizeAndColor(
                        productVariantBeans.getProductId(),
                        productVariantBeans.getSize(),
                        productVariantBeans.getColor());
                if(productVariantsList.size() > 0){
                    return "Sản phẩm đã tồn tại !!!";
                }
                productVariants = new ProductVariants(); // tạo mới để thêm
            }

            // tìm màu theo id
            Color color = colorJPA.findById(productVariantBeans.getColor()).orElse(null);
            if (color == null) {
                return "Màu không tồn tại";
            }

            //Tìm size theo id
            Size size = sizeJPA.findById(productVariantBeans.getSize()).orElse(null);
            if (size == null) {
                return "Size không tồn tại";
            }

            // tìm sản phẩm theo id
            Product product = productJPA.findById(productVariantBeans.getProductId());

            if (product == null) {
                return "sản phẩm không tồn tại";
            }

            // chuyển dữ liệu từ bean sang entity
            productVariants.setProduct(product);
            productVariants.setColor(color);
            productVariants.setSize(size);
            productVariants.setQuantity(productVariantBeans.getQuantity());
            productVariants.setPrice(productVariantBeans.getPrice());
            productVariants.setActived(productVariantBeans.isActived());

            productVariantJPA.save(productVariants); // lưu biến thể
        } catch (Exception e) {
            return "Có lỗi khi thực hiện lưu thông tin";
        }
        return null;
    }


}
