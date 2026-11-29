package fr.cytech.jeegroupj.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "claim_comment")
public class ClaimComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 2000)
    private String content;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "author_id", nullable = false)
    private User author;

    protected ClaimComment() { }
    public ClaimComment(String content, Claim claim, User author) {
        this.content = content;
        this.claim = claim;
        this.author = author;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public User getAuthor() { return author; }
    public Claim getClaim() { return claim; }
}
