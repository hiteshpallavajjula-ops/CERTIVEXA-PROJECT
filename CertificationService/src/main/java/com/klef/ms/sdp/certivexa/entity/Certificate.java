package com.klef.ms.sdp.certivexa.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



@Entity
@Table(name = "certificates")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Certificate {
	
	@Id
    private UUID certificateId;
	
	@Column(nullable = false)
    private Long userId;

	@Column(nullable = false)
    private String courseName;

	@Column(nullable = false)
    private LocalDate issueDate;

	@Column(nullable = false)
    private LocalDate expiryDate;

	@Column(nullable = false,unique = true)
    private String certificateHash;
	
	@Column(nullable = false,length=512)
    private String digitalSignature;

	
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CertificateStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
