package com.jansamadhan.entity;

import com.jansamadhan.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "emergency_complaints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyComplaint extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", unique = true, nullable = false)
    private Complaint complaint;

    private int escalationLevel;
}
