
package com.pulse.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pulse.entity.Call;

import jakarta.persistence.LockModeType;

public interface CallRepository extends JpaRepository<Call, Long> {

    Optional<Call> findByIdAndCallerId(Long id, Long callerId);

    List<Call> findByCallerId(Long callerId);

    boolean existsByCallerIdAndStatus(Long callerId, String status);

    // Find the caller's currently active call.
    Optional<Call> findByCallerIdAndStatus(Long callerId, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Call c WHERE c.id = :callId")
    Optional<Call> findByIdForUpdate(@Param("callId") Long callId);
}
