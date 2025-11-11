package org.example.Fashion_Store.Ajax;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Fashion_Store.Sevice.UserSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// RestController là m,ọi phương thức sẽ trả veef dữ liệu thay vì trả về tranng html
// khong dùng controller vì chỉ xu lí dữ liệu trên rep không càn phải trả về trang nào cả
@RestController
// neus không đăng kí đdduownwgf dẫn ở đây thì bên fetch sẽ phải gọi localhost:8080/
@RequestMapping("/apiUser")
    public class UserAjax {

    @Autowired
    UserSevice userSevice;

    // lớp này để dùng để chứa dữ liệu từ json mà không dùng model vì nếu dùng model
    // là lấy hét thong tin mà như vậy thì có thể lộ thoong tin ra ngoài
//    trong khi ử dụng lớp này thì chỉ có id và traạng thái

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRequest {
        private int id;
        private boolean status;
    }


//@RequestBody UserRequest request dùng để chuyển chuoix json thành chuoix java bình thường và gán vaào model
    @PostMapping("/read")
    public ResponseEntity<String> read(@RequestBody UserRequest userRequest) {

     boolean checkupdateActive = userSevice.updateActive(userRequest.getId(), userRequest.isStatus());

     if(checkupdateActive) {
         return ResponseEntity.ok("đã xong nhiệm vụ !");
     } else {
         return ResponseEntity.ok("lỗi rồi má");
     }

    }

}
