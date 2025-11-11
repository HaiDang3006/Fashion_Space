package org.example.Fashion_Store.Sevice;

import jakarta.servlet.http.*;
import org.example.Fashion_Store.Beans.UserBean;
import org.example.Fashion_Store.Jpas.AddressJpa;
import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.Address;
import org.example.Fashion_Store.Model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
@Service
public class UserSevice {
    @Autowired
    private UserJPA userJPA;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    HttpServletResponse response;

    @Autowired
    private ImageService imageService;

    @Autowired
    AddressJpa addressJpa;

    private UserBean userBean;

    public boolean register(UserBean userBean) {

        if (userJPA.findByEmail(userBean.getEmail()) != null) {
            return false;
        }

        String hashedPassword = passwordEncoder.encode(userBean.getPassword());

        User user = new User();
        user.setPassword(hashedPassword);
        user.setFullname(userBean.getFullName());
        user.setEmail(userBean.getEmail());
        user.setImage("https://cdn-icons-png.flaticon.com/512/1144/1144760.png");
        user.setActived(true);
        user.setRole(1);

        userJPA.save(user);

        return true;
    }

    public boolean changePass(UserBean userBean, HttpServletRequest request) {

        // lấy thông tin user từ cookie
        Optional<User> userId = getUserFromCookie(request);

        //   kiểm tra xem có uuser hay không nếu không có trả về false
        if (userId.isEmpty() || userJPA.findById(userId.get().getId()).isEmpty()) {
            return false;
        }

        // mã hóa mật khẩu mới
        String hashedPassword = passwordEncoder.encode(userBean.getPassword());

        // Lấy user từ database
        User user = userId.get();
        user.setPassword(hashedPassword); // cập nhật lại mật khẩu mới đã mã hóa

        // lưu lại
        userJPA.save(user);

        return true;
    }

    public boolean resetPass(String email, String newPassword) {
        System.out.println("Đang reset mật khẩu cho email: " + email);

        // Tìm user theo email
        User user = userJPA.findByEmail(email);
        if (user == null) {
            System.out.println("Không tìm thấy user với email: " + email);
            return false;
        }

        // Mã hóa mật khẩu mới
        String hashedPassword = passwordEncoder.encode(newPassword);
        System.out.println("Mật khẩu mới đã mã hóa: " + hashedPassword);

        // Cập nhật mật khẩu
        user.setPassword(hashedPassword);
        userJPA.save(user);

        // Kiểm tra xem mật khẩu đã được lưu chưa
        User updatedUser = userJPA.findByEmail(email);
        System.out.println("Mật khẩu sau khi lưu: " + updatedUser.getPassword());

        return true;
    }


    public String checkLogin(String email, String password, HttpServletResponse response) {

        User user = userJPA.findByEmail(email);

        if (user == null) {
            return "Tài khoản không tồn tại!";
        }

        if (!user.isActived()) {
            return "Tài khoản đã bị vô hiệu hóa!";
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            Cookie userCookie = new Cookie("userCookie", String.valueOf(user.getId()));
            userCookie.setMaxAge(2 * 24 * 60 * 60);  // đoạn này để lưu cookie trong 2 ngày
            userCookie.setPath("/"); // Áp dụng cookie cho toàn bộ
            response.addCookie(userCookie);

            Cookie roleCookie = new Cookie("role", String.valueOf(user.getRole()));
            roleCookie.setMaxAge(60 * 60 * 24); // 1 ngày
            roleCookie.setPath("/");
            response.addCookie(roleCookie);
//            session.setAttribute("userSession", user); // Lưu vào session
            return null;
        }

        return "Tài khoản hoặc mật khẩu không đúng!";
    }

    // Phương thức lấy thông tin người dùng từ cookie đã lưu
    public Optional<User> getUserFromCookie(HttpServletRequest request) {
        // Lấy danh sách tất cả cookie từ request
        Cookie[] cookies = request.getCookies();
        if (cookies != null) { // Kiểm tra xem có cookie nào không
            for (Cookie cookie : cookies) {
                // Kiểm tra xem cookie có tên là "userCookie" không
                if (cookie.getName().equals("userCookie")) {
                    try {
                        // Chuyển giá trị cookie (ID của user) từ String sang Integer
                        int userId = Integer.parseInt(cookie.getValue());
                        // Tìm kiếm user trong database bằng ID và trả về
                        return userJPA.findById(userId);
                    } catch (NumberFormatException e) {
                        // Nếu cookie không phải số hợp lệ, trả về Optional rỗng
                        return Optional.empty();
                    }
                }
            }
        }
        // Nếu không tìm thấy cookie hoặc không có cookie nào, trả về Optional rỗng
        return Optional.empty();
    }

    public Optional<Integer> getRoleFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("role")) {
                    try {
                        return Optional.of(Integer.parseInt(cookie.getValue()));
                    } catch (NumberFormatException e) {
                        return Optional.empty();
                    }
                }
            }
        }
        return Optional.empty();
    }

    public boolean updateActive(int id, boolean active) {

        Optional<User> userOptional = userJPA.findById(id);

        if(!userOptional.isEmpty()) {
            User user = userOptional.get();
            user.setActived(active);
            userJPA.save(user);
            return true;

        }else {
            return false;
        }
    }

    // Phương thức cập nhật thông tin cá nhân của người dùng
    public void updateProfile(HttpServletRequest request, MultipartFile image, String fullname, String email) {
        // Lấy thông tin người dùng từ cookie
        Optional<User> userCookie = getUserFromCookie(request);

        // Kiểm tra xem người dùng có đăng nhập hay không
        if (userCookie.isEmpty()) {
            throw new RuntimeException("Người dùng chưa đăng nhập!");
        }

        // Lấy đối tượng User từ Optional
        User user = userCookie.get();

        // Kiểm tra và cập nhật họ tên nếu giá trị không rỗng
        if (fullname != null && !fullname.trim().isEmpty()) {
            user.setFullname(fullname);
        }

        // Kiểm tra và cập nhật email nếu giá trị không rỗng
        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email);
        }

        // Nếu người dùng có tải ảnh mới lên, lưu ảnh và cập nhật đường dẫn ảnh
        if (image != null && !image.isEmpty()) {
            String imagePath = imageService.saveImage(image); // Lưu ảnh và lấy đường dẫn
            user.setImage(imagePath);
        }

        // Lưu thông tin đã cập nhật vào database
        userJPA.save(user);
    }


    // Phương thức lưu địa chỉ của người dùng
    public void saveAddress(String name, String phone, String address, HttpServletRequest request, boolean defauls) {

        // Lấy thông tin người dùng từ cookie
        Optional<User> userId = getUserFromCookie(request);

        // Kiểm tra xem người dùng có đăng nhập hay không
        if (userId.isEmpty()) {
            throw new RuntimeException("Người dùng chưa đăng nhập!");
        }

        // Tạo một đối tượng Address mới để lưu thông tin địa chỉ
        Address addressBeans = new Address();
        addressBeans.setName(name);  //  tên người nhận
        addressBeans.setPhone(phone); //  số điện thoại
        addressBeans.setAddress(address); //  địa chỉ

        addressBeans.setDefaults(defauls);

        addressBeans.setUser(userId.get());

        // Lưu vào database
        addressJpa.save(addressBeans);
    }

}
