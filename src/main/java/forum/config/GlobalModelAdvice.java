package forum.config;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import forum.dao.entities.Account;
import forum.dao.services.ImageService;
import lombok.RequiredArgsConstructor;

@ControllerAdvice
@Component 
@RequiredArgsConstructor 
public class GlobalModelAdvice {

    private final ImageService imageService;

    @ModelAttribute("debugAvatar")
    public String debugAvatar(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "not authenticated";
        }
        return "auth: " + authentication.getName();
    }

    // @ModelAttribute("currentAvatar")
    // public String currentAvatar(Authentication authentication) {
    //     if (authentication == null || !authentication.isAuthenticated()) {
    //         return null;
    //     }

    //     return imageService.getImage("defaultPfp.png");
    // }

    @ModelAttribute("currentAvatar")
    public String currentAvatar(Authentication authentication) throws Exception {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Account account = (Account) authentication.getPrincipal();
        String pfpPath = account.getPfpPath();
        
        // Fall back to default if no avatar is set
        if (pfpPath == null || pfpPath.isBlank()) {
            pfpPath = "defaultPfp.png";
        }
        
        return imageService.getImageUrl(pfpPath);
    }
}