package forum.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import forum.dao.entities.Account;
import forum.dao.services.AccountService;
import forum.exceptions.DuplicateEmailException;
import forum.exceptions.DuplicateUsernameException;
import forum.exceptions.InvalidEmailException;
import forum.exceptions.InvalidPasswordException;
import forum.exceptions.InvalidUsernameException;
import forum.model.LoginForm;
import forum.model.RegistrationForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class LoginController {

    private final AccountService accountService;

    // @GetMapping("/login")
    // public String displayLoginPage(
    //     @RequestParam(value = "error", required = false) String error,
    //     @RequestParam(value = "logout", required = false) String logout, 
    //     Model model
    // ) {
    //     String errorMessge = null;
    //     if(error != null) {
    //         errorMessge = "Username or Password is incorrect !!";
    //     }
    //     if(logout != null) {
    //         errorMessge = "You have been successfully logged out !!";
    //     }
    //     model.addAttribute("errorMessge", errorMessge);
    //     return "login.html";
    // }

    @GetMapping("/login")
    public String displayLoginPage(
            @RequestParam(value = "usernameError", required = false) String usernameError,
            @RequestParam(value = "passwordError", required = false) String passwordError,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (usernameError != null) {
            model.addAttribute("usernameError", "Invalid Username");
        } if (passwordError != null) {
            model.addAttribute("passwordError", "Invalid Password");
        } if (logout != null) {
            model.addAttribute("info", "You have been logged out");
        }

        model.addAttribute("loginForm", new LoginForm());
        return "login.html";
    }


    @GetMapping("/register")
    public String displayRegistrationPage(Model model) {
        if (!model.containsAttribute("registrationForm")) {
            model.addAttribute("registrationForm", new RegistrationForm());
        }
        return "register.html";
    }

    @PostMapping("/register")
    public String postRegistrationPage(
            @Valid @ModelAttribute("registrationForm") RegistrationForm registrationForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "register.html";
        }
        
        try {
            accountService.newUser(
                registrationForm.getUsername(),
                registrationForm.getEmail(),
                registrationForm.getPassword()
            );
        } catch (DuplicateUsernameException e) {
            bindingResult.rejectValue("username", "error.duplicate", "Username is already taken");
            return "register.html";
        } catch (DuplicateEmailException e) {
            bindingResult.rejectValue("email", "error.duplicate", "Email is already taken");
            return "register.html";
        } catch (InvalidUsernameException e) {
            bindingResult.rejectValue("username", "error.invalid", "Username is Invalid");
            return "register.html";
        } catch (InvalidEmailException e) {
            bindingResult.rejectValue("email", "error.invalid", "Email is Invalid");
            return "register.html";
        } catch (InvalidPasswordException e) {
            bindingResult.rejectValue("password", "error.invalid", "Password is Invalid");
            return "register.html";
        }
        
        return "redirect:/login.html";
    }

}