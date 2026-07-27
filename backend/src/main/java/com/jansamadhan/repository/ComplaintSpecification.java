package com.jansamadhan.repository;

import com.jansamadhan.entity.Complaint;
import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.enums.Priority;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ComplaintSpecification {

    private ComplaintSpecification() {
    }

    public static Specification<Complaint> hasStatus(ComplaintStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Complaint> hasCategoryId(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Complaint> hasDepartmentId(Long departmentId) {
        return (root, query, cb) -> departmentId == null ? null : cb.equal(root.get("category").get("department").get("id"), departmentId);
    }

    public static Specification<Complaint> hasWardId(Long wardId) {
        return (root, query, cb) -> wardId == null ? null : cb.equal(root.get("location").get("ward").get("id"), wardId);
    }

    public static Specification<Complaint> hasPriority(Priority priority) {
        return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
    }

    public static Specification<Complaint> createdAfter(Instant from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<Complaint> createdBefore(Instant to) {
        return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<Complaint> belongsToCitizen(UUID citizenId) {
        return (root, query, cb) -> citizenId == null ? null : cb.equal(root.get("citizen").get("id"), citizenId);
    }

    public static Specification<Complaint> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("isDeleted"), false);
    }

    public static Specification<Complaint> combine(List<Specification<Complaint>> specs) {
        if (specs == null || specs.isEmpty()) {
            return isNotDeleted();
        }
        Specification<Complaint> result = isNotDeleted();
        for (Specification<Complaint> spec : specs) {
            if (spec != null) {
                result = result.and(spec);
            }
        }
        return result;
    }
}
