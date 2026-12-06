package ua.chnu.websecurity.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Task 10: one audit note = one API request (who, how authenticated, what, result). */
@Entity
@Table(name = "audit_note")
public class AuditNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(length = 100)
    private String username;

    /** JWT, BASIC or ANONYMOUS */
    @Column(length = 20)
    private String authType;

    /** "jti" claim of the JWT (null for Basic). */
    @Column(length = 64)
    private String tokenId;

    @Column(length = 10)
    private String httpMethod;

    @Column(length = 500)
    private String requestPath;

    private int statusCode;

    @Column(length = 64)
    private String ipAddress;

    protected AuditNote() {
    }

    public AuditNote(String username, String authType, String tokenId, String httpMethod,
                     String requestPath, int statusCode, String ipAddress) {
        this.createdAt = Instant.now();
        this.username = username;
        this.authType = authType;
        this.tokenId = tokenId;
        this.httpMethod = httpMethod;
        this.requestPath = requestPath;
        this.statusCode = statusCode;
        this.ipAddress = ipAddress;
    }

    public Long getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getUsername() {
        return username;
    }

    public String getAuthType() {
        return authType;
    }

    public String getTokenId() {
        return tokenId;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}
