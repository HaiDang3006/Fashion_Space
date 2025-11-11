package org.example.Fashion_Store.components;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.Fashion_Store.Sevice.UserSevice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class PermissionComponents implements HandlerInterceptor {

    @Autowired
    UserSevice userSevice;

    //    nó được goị trước khi hàm controller được gọi thay vì chạy vào
//    controller thì nó sẽ chạy vào đây trước rồi controller mới chạy
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // lâấy ra role từ cookie đã lưu
        int role = userSevice.getRoleFromCookie(request).orElse(-1);
        String path = request.getRequestURI();

        // nếu role != 0  và có  đường dẫn là /Admin thì chuyển về /
        if(role != 0 && path.contains("/Admin")){
            response.sendRedirect("/");
            return false;
        }

        // role == 0 cho phép truy cập mọi đường dẫn
        if(role == 0){
            return true;
        }

        // role == 0 và có đường dẫn /Admin thì cho truy cập
        if (role == 0 && path.contains("/Admin")) {
            return true;
        }else if(role != 0) { // cho truy cập toàn bộ trừ /Admin
            return true;
        }  else{
            return false;
        }
    }

    // Được gọi khi controller bắt đầu thục thi
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }



    // nó sẽ được chạy trước khi giao diện được render
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
