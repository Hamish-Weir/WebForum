package forum.controllers;

import org.springframework.ui.Model;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import forum.dao.entities.Account;
import forum.dao.entities.Comment;
import forum.dao.entities.Forum;
import forum.dao.entities.Like;
import forum.dao.entities.Thread;
import forum.dao.services.CommentService;
import forum.dao.services.ForumService;
import forum.dao.services.ImageService;
import forum.dao.services.LikeService;
import forum.dao.services.ThreadService;
import forum.model.CommentWithAvatarAndLikes;
import forum.model.ForumWithAvatar;
import forum.model.ThreadWithAvatar;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;


@Controller
@RequestMapping(value = "/forums", produces = MediaType.TEXT_HTML_VALUE)
@RequiredArgsConstructor 
public class ForumController {
    
    private final CommentService commentService;
    private final ForumService forumService;
    private final LikeService likeService;
    private final ThreadService threadService;
    private final ImageService imageService;

    // Forums
    @GetMapping()
    public String listForums(Model model, @RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize) {

        model.addAttribute("pageName", "Forums");
        model.addAttribute("pageDescription", "List of Forums");

        try {
            Page<Forum> page = forumService.getForums(pageNum, pageSize);

            List<ForumWithAvatar> forumWithAvatar = page.getContent().stream()
                .map(forum -> {
                    String avatarUrl = forum.getLastPoster() != null 
                        ? imageService.getImageUrl(forum.getLastPoster().getPfpPath())
                        : null;
                    return new ForumWithAvatar(forum, avatarUrl);
                })
                .toList();

    
            model.addAttribute("forums", forumWithAvatar);
            model.addAttribute("page", page);
            

            return "forums/home";

        } catch (EntityNotFoundException e) {

            model.addAttribute("error", e.getMessage());

            return "error";
        }


        
    }

    @PostMapping() // ADMIN ONLY!!!
    @PreAuthorize("hasRole('ADMIN') and #id == authentication.principal.id")
    public String postForum(
        @RequestParam("title") String title,
        @RequestParam("body") String body
    ) {
        
        forumService.newForum(title, body);

        return "redirect:/forums";
    }


    @GetMapping("/forum/{forumId}")
    public String viewForum(@PathVariable Long forumId, Model model, @RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize) {

        try {
            Forum forum = forumService.getForum(forumId);
            Page<Thread> page = threadService.getThreadsByForumIdPage(forumId, pageNum, pageSize);
            
            List<ThreadWithAvatar> threadWithAvatar = page.getContent().stream()
                .map(thread -> {
                    String creatorAvatarUrl = thread.getUser() != null
                        ? imageService.getImageUrl(thread.getUser().getPfpPath())
                        : null;

                    String lastPosterAvatarUrl = thread.getLastPoster() != null
                        ? imageService.getImageUrl(thread.getLastPoster().getPfpPath())
                        : null;

                    return new ThreadWithAvatar(thread, creatorAvatarUrl, lastPosterAvatarUrl);})
                .toList();

    
            model.addAttribute("forum", forum);
    
            model.addAttribute("threads", threadWithAvatar);
            model.addAttribute("page", page);
            
    
            return "forums/forum";

        } catch (EntityNotFoundException e) {

            model.addAttribute("error", e.getMessage());

            return "error";
        }
    }

    @PostMapping("/forum/{forumId}")
    @PreAuthorize("hasRole('USER') and #id == authentication.principal.id")
    public String postThread(
        @PathVariable Long forumId, 
        @AuthenticationPrincipal Account userDetails, 
        @RequestParam("title") String title,
        @RequestParam("body") String body
    ) {
        
        Thread t = threadService.newThread(forumId, userDetails.getId(), title, body);

        return "redirect:/forums/thread/" + t.getId();
    }

    @GetMapping("/thread/{threadId}")
    public String viewThread(@PathVariable Long threadId, Model model, @RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize) {

        Thread thread = threadService.getThread(threadId);
        Page<Comment> page = commentService.getCommentsByThreadIdPage(threadId, pageNum, pageSize);
        
        List<CommentWithAvatarAndLikes> threadWithAvatar = page.getContent().stream()
            .map(comment -> {
                String avatarUrl = comment.getUser() != null
                    ? imageService.getImageUrl(comment.getUser().getPfpPath())
                    : null;

                List<Account> likers = likeService.getLikersByCommentId(comment.getId());
                Long likes = Long.valueOf(likers.size());

                return new CommentWithAvatarAndLikes(comment, avatarUrl, likes, likers);})
            .toList();


        model.addAttribute("thread", thread);

        model.addAttribute("comments", threadWithAvatar);
        model.addAttribute("page", page);
        

        return "forums/thread";
    }

    @PostMapping("/thread/{threadId}")
    @PreAuthorize("hasRole('USER') and #id == authentication.principal.id")
    public String postComment(
        @PathVariable Long threadId, 
        @AuthenticationPrincipal Account userDetails, 
        @RequestParam("body") String body
    ) {
        
        commentService.newComment(threadId, userDetails.getId(), body);

        return "redirect:/forums/thread/" + threadId;
    }

    @PostMapping("/thread/{threadId}/{commentId}/like")
    public String postLike(
        @PathVariable Long threadId, 
        @PathVariable Long commentId, 
        @AuthenticationPrincipal Account userDetails
    ) {
        
        Like like = likeService.newLike(commentId, userDetails.getId());

        return "redirect:/forums/thread/" + like.getComment().getThread().getId(); // This bit of code is ass, you dont need to reload the page
    }

    
}