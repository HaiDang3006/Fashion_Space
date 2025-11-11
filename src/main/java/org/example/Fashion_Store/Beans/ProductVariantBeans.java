package org.example.Fashion_Store.Beans;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProductVariantBeans {

    private int id;

    private int productId;

    private boolean actived;

    @Min(value = 10000, message = "Giá tiền tối thiểu là 10000")
    private int price;

    @Min(value = 1, message = "Vui lòng nhập số lượng sản phẩm là số dương")
    private int quantity;

    @Min(value = 1, message = "Vui lòng chọn màu")
    private int color;

    @Min(value = 1, message = "Vui lòng chọn kích cỡ")
    private int size;
}
