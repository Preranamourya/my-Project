package com.CrimeReporting.Map.Repository;

import com.CrimeReporting.Map.Entitiies.Crime;
import org.springframework.data.jpa.repository.JpaRepository;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public interface CrimeRepository extends JpaRepository<Crime , UUID> {

    List<Crime> findByUser_UserIdAndCreatedAtAfter(UUID userId, Timestamp time);

    List<Crime> findByCreatedAtAfter(Timestamp time);
}