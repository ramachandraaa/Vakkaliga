package com.Vakkaliga.Vakkaliga.repository;

import com.Vakkaliga.Vakkaliga.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    boolean existsByFID(String fid);
    List<Farmer> findByFIDIn(Set<String> fids);
    Optional<Farmer> findByFID(String fid); // new method
}
