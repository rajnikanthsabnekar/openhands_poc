package com.ecommerce.orderms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "AUDIT_LOG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AUDIT_ID")
    @EqualsAndHashCode.Include
    private Long auditId;

    @CreationTimestamp
    @Column(name = "EVENT_TIME")
    private LocalDateTime eventTime;

    @Size(max = 100)
    @Column(name = "COMPONENT", length = 100)
    private String component;

    @Size(max = 100)
    @Column(name = "ACTION", length = 100)
    private String action;

    @Lob
    @Column(name = "DETAILS")
    private String details;
}