package org.example.Fashion_Store.Beans;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBean {

    @NotBlank(message = "không được bỏ trống")
    private String password;

//    @NotBlank(message = "không được bỏ trống")
    private String fullName;

    @NotBlank(message = "không được bỏ trống")
    private String email;

    private MultipartFile image;


}
