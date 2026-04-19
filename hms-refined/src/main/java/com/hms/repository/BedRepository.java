package com.hms.repository;

import com.hms.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BedRepository extends JpaRepository<Bed, Long> {

    List<Bed> findByRoomId(Long roomId);

    List<Bed> findByRoomIdAndStatus(Long roomId, Bed.BedStatus status);

    Optional<Bed> findFirstByRoomIdAndStatus(Long roomId, Bed.BedStatus status);
}
