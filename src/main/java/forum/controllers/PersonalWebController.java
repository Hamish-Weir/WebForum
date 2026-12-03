package forum.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import forum.dao.entities.Account;
import forum.dao.services.AccountService;
import lombok.RequiredArgsConstructor;

@Controller 
@RequiredArgsConstructor 
public class PersonalWebController {
    
    AccountService accountService;

    public String getProfile(@RequestParam Long id, Model model) {
        Account account = accountService.findById(id);

        model.addAttribute("account", account);

        return "profile";
    }

    @PostMapping("/thread/{threadId}")
    public ResponseEntity<HttpStatus> postComment(@PathVariable Long threadId, @AuthenticationPrincipal Account userDetails, @RequestBody String entity) {
        
        return ResponseEntity.ok(HttpStatus.OK);
    }
}
