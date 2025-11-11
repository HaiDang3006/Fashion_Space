package org.example.Fashion_Store.Controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.Fashion_Store.Beans.UserBean;
import org.example.Fashion_Store.Jpas.AddressJpa;
import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.Address;
import org.example.Fashion_Store.Model.User;
import org.example.Fashion_Store.Sevice.OtpService;
import org.example.Fashion_Store.Sevice.UserSevice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;


@Controller
public class LoginController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    UserSevice userSevice;

    @Autowired
    UserJPA userJPA;

    @Autowired
    AddressJpa addressJpa;

    @Autowired
    OtpService otpService;



    @GetMapping("/login")
    public String login(Model model) {
        return "Account/login";
    }


    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("userBean") UserBean userBean,
            Model model, HttpServletResponse response) {

        String checkLogin = userSevice.checkLogin(userBean.getEmail(), userBean.getPassword(), response);

        if (checkLogin != null) {
            System.out.println("Đăng nhập thất bại: " + checkLogin);
            model.addAttribute("loginError", checkLogin);
            return "Account/login";
        }

        model.addAttribute("loginError", checkLogin);

        return "redirect:/checkrole";

    }


    @GetMapping("/register")
    public String register(Model model) {

        model.addAttribute("userBean", new UserBean());
        return "Account/register";
    }

    // xóa dữ liệu của cookie
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie userCookie = new Cookie("userCookie", null);
        userCookie.setMaxAge(0); // Xóa cookie ngay lập tức
        userCookie.setPath("/");
        response.addCookie(userCookie);

        Cookie roleCookie = new Cookie("role", null);
        roleCookie.setMaxAge(0);
        roleCookie.setPath("/");
        response.addCookie(roleCookie);

        return "redirect:/"; // Quay về trang đăng nhập
    }


    @GetMapping("/change_password")
    public String changePassword(Model model) {
        return "Account/change_password";
    }


    @GetMapping("/profile")
    public String profile(Model model, HttpServletRequest request) {
        // lấy user từ cookie
        Optional<User> user = userSevice.getUserFromCookie(request);
        // nếu không có user nào th chuyển vè trang login
        if (user.isEmpty()) {
            return "redirect:/login"; // Chuyển hướng về trang login nếu chưa đăng nhập
        }
        // lấy thông tin user từ userId lấy từ cookie
        User userProfile = userJPA.findById(user.get().getId()).orElse(null);
        model.addAttribute("userProfile", userProfile);
        // tìm danh sách địa chỉ theo user
        model.addAttribute("address", addressJpa.findByUser(userProfile));
        return "Account/profile";
    }

    @GetMapping("/forgot_password")
    public String forgotPassword(Model model) {
        return "Account/forgot_password";
    }


    @PostMapping("/forgot_password")
    public String forgotPasswordSubmit(@RequestParam("email") String email, Model model, HttpServletResponse response) {
        User user = userJPA.findByEmail(email);
        if (user == null) {
            model.addAttribute("error", "Email không tồn tại trong hệ thống!");
            return "/Account/forgot_password";
        }
        // Tạo mã OTP
        String otp = otpService.generateOtp();

        String hashedOtp = BCrypt.hashpw(otp, BCrypt.gensalt()); // Mã hóa OTP

        // Gửi email chứa mã OTP
        otpService.sendOtpEmail(email, otp);

        // Lưu email vào cookie
        Cookie emailCookie = new Cookie("email", email);
        emailCookie.setMaxAge(10 * 60); // Cookie tồn tại 10 phút
        emailCookie.setPath("/"); // Áp dụng cho toàn bộ trang web
        response.addCookie(emailCookie);

        // Lưu OTP vào cookie
        Cookie otpCookie = new Cookie("otpcookie", hashedOtp);
        otpCookie.setMaxAge(30); // 30 giây hết hạn
        otpCookie.setPath("/");
        response.addCookie(otpCookie);
        System.out.println("otp đã lưuuuuuuuuuuuuuuu " + otpCookie);

        return "redirect:/verify_otp";
    }


    @GetMapping("/verify_otp")
    public String otp(Model model) {
        model.addAttribute("success", "Mã otp đã được gửi về Email");
        return "Account/otp";
    }

    @PostMapping("/verify_otp")
    public String otpSubmit(@RequestParam("otp") String otp, Model model,
                            HttpServletRequest request, HttpServletResponse response) {

        // Lấy OTP đã mã hóa từ cookie
        String storedHashedOtp = otpService.getCookieValue(request, "otpcookie");

        // Kiểm tra xem cookie có tồn tại không
        if (storedHashedOtp == null || storedHashedOtp.isEmpty()) {
            model.addAttribute("errorOtp", "Mã OTP không hợp lệ hoặc đã hết hạn!");
            return "Account/otp";
        }

        // So sánh OTP nhập vào với mã OTP đã mã hóa
        if (!BCrypt.checkpw(otp, storedHashedOtp)) {
            model.addAttribute("errorOtp", "Mã OTP không hợp lệ hoặc đã hết hạn!");
            return "Account/otp";
        }


        // Xóa cookie OTP sau khi xác nhận thành công (bảo mật)
        Cookie otpCookie = new Cookie("otpcookie", "");
        otpCookie.setMaxAge(0); // Hết hạn ngay lập tức
        otpCookie.setPath("/");
        response.addCookie(otpCookie);

        return "redirect:/reset_password";
    }


    @GetMapping("/reset_password")
    public String resetPassword(@CookieValue(value = "email", defaultValue = "") String email, Model model) {
        model.addAttribute("email", email);
        return "Account/reset_password";
    }

    @PostMapping("/reset_password")
    public String resetPassword(@CookieValue(value = "email", defaultValue = "") String email,
                                Model model, @RequestParam("newPassword") String newPassword,
                                @RequestParam("confirmPassword") String confirmPassword, HttpServletResponse response) {

        // Kiểm tra mật khẩu mới và xác nhận có khớp không
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorChange", "Mật khẩu xác nhận không khớp");
            return "Account/reset_password";
        }


        // gọi tới changepass để cập nhâật mật khẩu trong database
        boolean isChanged = userSevice.resetPass(email, newPassword);

        if (isChanged) { // nếu  đổi mật khẩu thành công thì đăng xuất và chuyển về login
            // Xóa cookie email sau khi đổi mật khẩu
            Cookie emailCookie = new Cookie("email", null);
            emailCookie.setMaxAge(0);
            emailCookie.setPath("/");
            response.addCookie(emailCookie);
            return "redirect:/login";
        }
        model.addAttribute("errorChange", "Đổi mật khẩu thất bại, vui lòng thử lại!");
        return "Account/reset_password";
    }




    @GetMapping("/checkrole")
    public String checkrole(HttpServletRequest request){
        Optional<User> user = userSevice.getUserFromCookie(request);
        if (user.get().getRole() == 0) {
            return "redirect:/Admin";
        } else {
            return "redirect:/";
        }
    }


    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("userBean") UserBean userBean, Errors errors,
                           Model model) {

        if (errors.hasErrors()) {
            return "/Account/register";
        }
        boolean checkRegister = userSevice.register(userBean);
        if (checkRegister) {
            return "redirect:/login";
        } else {
            model.addAttribute("errorEmail", "*Email đã tồn tại");
            return "Account/register";
        }
    }

    @PostMapping("/change_password")
    public String changePassword(@RequestParam("oldPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 Model model, HttpServletRequest request) {

        // lấy thoong tin user từ cookie
        Optional<User> userId = userSevice.getUserFromCookie(request);
        if (userId == null) {
            return "redirect:/login";
        }

        // Lấy đối tượng User từ Optional
        User user = userId.get();

        // Kiểm tra mật khẩu hiện tại có đúng không (so sánh với mật khẩu đã mã hóa)
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            model.addAttribute("errorCurrentPassword", "Mật khẩu hiện tại không đúng");
            return "Account/change_password";
        }

        // Kiểm tra mật khẩu mới và xác nhận có khớp không
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorConfirmPassword", "Mật khẩu xác nhận không khớp");
            return "Account/change_password";
        }

        UserBean userBean = new UserBean();
        userBean.setPassword(newPassword); // Mật khẩu mới chưa mã hóa
        // gọi tới changepass để cập nhâật mật khẩu trong database
        boolean isChanged = userSevice.changePass(userBean, request);

        if (isChanged) { // nếu  đổi mật khẩu thành công thì đăng xuất và chuyển về login
            return "redirect:/logout";
        } else {
            model.addAttribute("error", "Có lỗi xảy ra khi đổi mật khẩu");
            return "Account/change_password";
        }
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam(value = "fullname", required = false) String fullname,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpServletRequest request) {

        // gọi tới hàm update profile để cập nhật dữ liệu mới
        userSevice.updateProfile(request, image, fullname, email);

        return "redirect:/profile"; // Chuyển hướng về trang profile sau khi cập nhật
    }

    @PostMapping("/address")
    public String addAddress(@RequestParam(value = "name", required = false) String name,
                             @RequestParam(value = "phone", required = false) String phone,
                             @RequestParam(value = "address", required = false) String address,
                             @RequestParam(value = "default", required = false) boolean defaults,
                             HttpServletRequest request) {

        Optional<User> user = userSevice.getUserFromCookie(request);

        Address address1 = addressJpa.findAddressByUser(user.get().getId());

        if (defaults) {
            if(address1 != null) {
                address1.setDefaults(false);
                addressJpa.save(address1);
            }
            userSevice.saveAddress(name, phone, address, request, defaults);
        } else {
            defaults = false;
            userSevice.saveAddress(name, phone, address, request, defaults);
        }


        return "redirect:/profile";
    }

    @PostMapping("/address/update")
    public String updateAddress(@RequestParam("id") int id,
                                @RequestParam("name") String name,
                                @RequestParam("phone") String phone,
                                @RequestParam("address") String address,
                                HttpServletRequest request) {
        // lấy user từ cookie
        Optional<User> user = userSevice.getUserFromCookie(request);
        if (user.isEmpty()) {
            return "redirect:/login";
        }

        // tìm địa chỉ theo id
        Address address1 = addressJpa.findById(id).orElse(null);
        // nếu không tháy thì đá sang profile
        if (address1 == null) {
            return "redirect:/profile";
        }
        // Cập nhật thông tin mới cho địa chỉ
        address1.setName(name);
        address1.setPhone(phone);
        address1.setAddress(address);
        address1.setUser(user.get()); // gán userid cho địa chỉ
        addressJpa.save(address1);

        return "redirect:/profile";
    }

    @GetMapping("/address/delete/{id}")
    public String deleteAddress(@PathVariable("id") int id, Model model) {
        // Tìm địa chỉ theo ID
        Optional<Address> address = addressJpa.findById(id);

        // nếu địa chi tồn tại thì xóa
        if (address.isPresent()) {
            Address address1 = address.get();
            addressJpa.delete(address1);
        }

        return "redirect:/profile";
    }


}
