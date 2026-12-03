package forum.model;
import java.util.List;

import forum.dao.entities.Account;
import forum.dao.entities.Comment;

public class CommentWithAvatarAndLikes {
    private Comment comment;
    private String avatarUrl;
    private Long likes;
    private List<Account> likers;

    public CommentWithAvatarAndLikes(Comment comment, String avatarUrl, Long likes, List<Account> likers ) {
        this.comment = comment;
        this.avatarUrl = avatarUrl;
        this.likes = likes;
        this.likers = likers;
    }

    public Comment getComment() { return comment; }
    public String getAvatarUrl() { return avatarUrl; }
    public Long getLikes() { return likes; }
    public List<Account> getLikers() { return likers; }
}