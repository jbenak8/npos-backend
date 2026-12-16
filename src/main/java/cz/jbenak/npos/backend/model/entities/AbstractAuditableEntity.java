package cz.jbenak.npos.backend.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Auditable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Optional;

@SuperBuilder
@ToString
@NoArgsConstructor
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AbstractAuditableEntity<I> implements Auditable<String, I, LocalDateTime> {

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, updatable = false)
    @CreatedBy
    private String createdBy;

    @Column(name = "updated_at")
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    @LastModifiedBy
    private String updatedBy;

    @Override
    public boolean isNew() {
        return createdAt == null;
    }

    @Override
    @NonNull
    public Optional<String> getCreatedBy() {
        return Optional.ofNullable(createdBy);
    }

    @Override
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    @NonNull
    public Optional<LocalDateTime> getCreatedDate() {
        return Optional.ofNullable(createdAt);
    }

    @Override
    public void setCreatedDate(@org.jspecify.annotations.NonNull LocalDateTime creationDate) {
        this.createdAt = creationDate;
    }

    @Override
    @NonNull
    public Optional<String> getLastModifiedBy() {
        return Optional.ofNullable(updatedBy);
    }

    @Override
    public void setLastModifiedBy(String lastModifiedBy) {
        this.updatedBy = lastModifiedBy;
    }

    @Override
    @NonNull
    public Optional<LocalDateTime> getLastModifiedDate() {
        return Optional.ofNullable(updatedAt);
    }

    @Override
    public void setLastModifiedDate(@org.jspecify.annotations.NonNull LocalDateTime lastModifiedDate) {
        this.updatedAt = lastModifiedDate;
    }
}
