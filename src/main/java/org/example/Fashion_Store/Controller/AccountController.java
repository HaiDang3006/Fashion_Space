package org.example.Fashion_Store.Controller;

import org.example.Fashion_Store.Jpas.UserJPA;
import org.example.Fashion_Store.Model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AccountController {

    @Autowired
    UserJPA userJPA;

        @GetMapping("/Admin/account")
        public String account(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model) {
            Pageable pageable = PageRequest.of(page, size);
            Page<User> list = userJPA.findAll(pageable);
            model.addAttribute("listUser", list);
            model.addAttribute("currentPage", page);
            model.addAttribute("pageSize", page);
            model.addAttribute("totalPages", list.getTotalPages());
            model.addAttribute("view", "Admin/Account/listAcc");
            return "Admin/Admin";
        }


    @ModelAttribute("accountActive")
    public String categoryActiveAttribute() {
        return "bg-orange-500 rounded-[5px]";
    }

}
