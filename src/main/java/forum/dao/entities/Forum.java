package forum.dao.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Null;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.CascadeType;

import java.time.LocalDateTime;
import java.util.List;



@Entity
@Table(name = "forums")
@Getter
@NoArgsConstructor 
public class Forum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255, nullable = false)
    private String title;

    @Lob
    @Column(length = 65535, nullable = false)
    private String body;



    @Column(nullable = false)
    private Long postCount = 0l;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_poster_id")
    private Account lastPoster;

    @Column(nullable = false)
    private LocalDateTime lastPostDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist 
    protected void onCreate() { 
        createdAt = LocalDateTime.now(); 
        lastPostDate = createdAt;
        postCount = 0l;
    }

    public Forum(String title, String body) {
        this.title = title;
        this.body = body;
    }


        /**  
        Safely updates last poster and postCount 
        */
    public void addPost(Thread thread) {

        if (thread.getCreatedAt().isAfter(lastPostDate)) { // Async, making sure this post is actualy the most recent one
            lastPostDate = thread.getCreatedAt();
            lastPoster = thread.getUser();
        }
        
        postCount++;
    }


    public String toString() {
        return "Forum{ID: " + id + ", Title: " + title + ", Body: " + body + ", Date:" + createdAt + "}";
    }

}