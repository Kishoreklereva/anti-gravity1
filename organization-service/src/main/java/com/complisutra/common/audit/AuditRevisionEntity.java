package com.complisutra.common.audit;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionEntity;

@Entity
@Table(name = "revision_info")
@RevisionEntity(AuditRevisionListener.class)
@AttributeOverrides({
        @AttributeOverride(name = "timestamp", column = @Column(name = "rev_timestamp")),
        @AttributeOverride(name = "id", column = @Column(name = "rev_id"))
})
@Data
public class AuditRevisionEntity extends DefaultRevisionEntity {
    @Column(name = "user_id")
    private String userID;
}
