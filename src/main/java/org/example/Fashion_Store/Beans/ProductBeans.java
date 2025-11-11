package org.example.Fashion_Store.Beans;


import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductBeans {

    private Optional<Integer> id;

    @NotBlank(message = "Không được bỏ trống")
    @Length(min = 5, max = 255, message = "Vui lòng nhập tên sản phẩm từ 5 - 255 ký tự")
    private String name;

    @Min(value = 1, message = "Vui lòng chọn danh mục")
    private int category;

    @NotBlank(message = "Không được bỏ trống")
    @Length(min = 5, max = 200, message = "Vui lòng nhập mô tả sản phẩm từ 5 - 200 ký tự")
    private String description;

    private boolean actived;

    @Min(value = 10000, message = "Giá tiền tối thiểu là 10000")
    private int price;

    @Min(value = 1, message = "Vui lòng nhập số lượng sản phẩm là số dương")
    private int quantity;

    @Min(value = 1, message = "Vui lòng chọn màu")
    private int color;

    @Min(value = 1, message = "Vui lòng chọn kích cỡ")
    private int size;

    private List<MultipartFile> images; // Cho phép chọn nhiều ảnh

    public String validateImages() {
        if (images == null && !id.isPresent()) {
            return "Vui lòng chọn hình ảnh";
        }

        for (MultipartFile image : images) {
            if (image.isEmpty() && !id.isPresent()) {
                return "Không được để trống hình ảnh";
            }

            double size = image.getSize() / 1024.0 / 1024.0; // Chuyển đổi từ bytes sang MB
            if (size > 20) {
                return "Mỗi ảnh không được vượt quá 20MB";
            }
        }
        return null; // Không có lỗi
    }

}
