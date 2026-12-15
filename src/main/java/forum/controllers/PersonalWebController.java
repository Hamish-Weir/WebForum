package forum.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import forum.dao.entities.Account;
import forum.dao.services.AccountService;
import forum.dao.services.CommentService;
import forum.dao.services.LikeService;
import forum.dao.services.ThreadService;
import lombok.RequiredArgsConstructor;

@Controller 
@RequiredArgsConstructor 
public class PersonalWebController {
    
    AccountService accountService;
    ThreadService threadService;
    CommentService commentService;
    LikeService likeService;

    @PreAuthorize("hasRole('USER') and #id == authentication.principal.id")
    public String getProfile(@RequestParam Long id, Model model) {
        Account account = accountService.findById(id);

        model.addAttribute("account", account);

        return "profile";
    }

}

