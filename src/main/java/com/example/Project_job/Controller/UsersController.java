package com.example.Project_job.Controller;

import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.Project_job.Entity.Users;
import com.example.Project_job.Entity.UsersType;
import com.example.Project_job.service.UsersService;
import com.example.Project_job.service.UsersTypeService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class UsersController {

    private final UsersService usersService;
    private final UsersTypeService usersTypeService;

    
    public UsersController(UsersService usersService, UsersTypeService usersTypeService) {
        this.usersService = usersService;
        this.usersTypeService = usersTypeService;
    }

    /**
     * GET /login - Display login page
     */


    /**
     * GET /register - Display registration page
     */
    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        // Add empty user object for form binding
        List<UsersType> userTypes = usersTypeService.getAllUserTypes();
        Users user = new Users();
        user.setUserTypeId(new UsersType());
        model.addAttribute("user", user);
        model.addAttribute("getAllTypes", userTypes);
        return "register";
    }

    /**
     * POST /register/new - Handle user registration
     */
    @PostMapping("/register/new")
    public String userRegistration(@Validated Users user, Model model) {
        Optional<Users> userOp = usersService.getUserByEmail(user.getEmail());
        if (userOp.isPresent()) {
            model.addAttribute("error", "Email already registered, try to login or register with other email.");
            List<UsersType> userTypes = usersTypeService.getAllUserTypes();
            model.addAttribute("getAllTypes", userTypes);
            model.addAttribute("user", new Users());
            return "register";
        }
        usersService.addNew(user);
        return "redirect:/dashboard/";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("user", new Users());
        return "login";
    }
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null){
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        return "redirect:/";
    }

}
