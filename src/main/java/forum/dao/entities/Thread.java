package forum.dao.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.PrePersist;
import java.time.LocalDateTime;

import org.springframework.context.annotation.Description;

@Entity
@Table(name = "threads")
@Getter
@NoArgsConstructor 
public class Thread {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forum_id", nullable = false, updatable = false)
    private Forum forum;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private Account user;

    @Column(length = 255, nullable = false)
    private String title;

    @Lob
    @Column(length = 65535, nullable = false)
    private String body;


    @Column(nullable = false)
    private Long postCount = 0L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_poster_id")
    private Account lastPoster;

    @Column(nullable = false)
    private LocalDateTime lastPostDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // @OneToMany(mappedBy = "comments", cascade = CascadeType.ALL)
    // private List<Comment> comments;

    
    @PrePersist 
    protected void onCreate() { 
        createdAt = LocalDateTime.now(); 
        lastPostDate = createdAt;
        postCount = 0l;
        lastPoster = user;
    }

    public Thread(Forum forum, Account user, String title, String body) {
        this.forum = forum;
        this.user = user;
        this.title = title;
        this.body = body;
    }

    /**  
        Safely updates last poster and postCount 
    */
    public void addPost(Comment comment) {

        if (comment.getCreatedAt().isAfter(lastPostDate)) { // Async, making sure this post is actualy the most recent one
            lastPostDate = comment.getCreatedAt();
            lastPoster = comment.getUser();
        }
        
        postCount++;
    }

    public String toString() {
        return "Thread{ID: " + id + ", Forum: " + forum.getId() + " User: " + user.getId() + ", Body: " + body + ", Date:" + createdAt + "}";
    }

}