package net.yassine.creditservice.repository;

import net.yassine.creditservice.entities.CreditRequest;
import net.yassine.creditservice.entities.CreditStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, Long> {
    Optional<CreditRequest> findByReference(String reference);

    @Query("""
            select c from CreditRequest c
            where (:customerId is null or c.customerId = :customerId)
              and (:status is null or c.status = :status)
            order by c.createdAt desc
            """)
    List<CreditRequest> search(Long customerId, CreditStatus status);
}
