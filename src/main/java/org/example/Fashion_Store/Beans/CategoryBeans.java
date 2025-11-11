package org.example.Fashion_Store.Beans;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryBeans {
    private int id;
    @NotBlank(message = "Vui lòng nhập tên danh mục")
    @Length(min = 2, message = "Vui lòng nhập tên danh mục ít nhất 2 ký tự")
    private String name;


    private boolean actived;
}
