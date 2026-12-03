package forum.dao.entities;


import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Table(name = "comments")
@Getter
@NoArgsConstructor 
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", nullable = false)
    private Thread thread;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Account user;

    @Lob
    @Column(length = 65535, nullable = false)
    private String body;

    @Column(nullable = false)
    private Long likeCount = 0l;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    // @OneToMany(mappedBy = "likes", cascade = CascadeType.ALL)
    // private List<Like> likes;

    
    @PrePersist 
    protected void onCreate() { 
        createdAt = LocalDateTime.now(); 
    }

    public Comment(Thread thread, Account user, String body) {
        this.thread = thread;
        this.user = user;
        this.body = body;
    }

    public void addLike() {
        likeCount++;
    }

    public void removeLike() {
        likeCount--;
    }

    public String toString() {
        return "Comment{ID: " + id + ", Thread: " + thread.getId() + " User: " + user.getId() + ", Body: " + body + ", Date:" + createdAt + "}";
    }

}