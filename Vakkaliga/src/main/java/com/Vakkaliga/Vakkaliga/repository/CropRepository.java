package com.Vakkaliga.Vakkaliga.repository;

import com.Vakkaliga.Vakkaliga.Crop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface CropRepository extends JpaRepository<Crop, Long> {
    boolean existsByName(String name);
    List<Crop> findByNameIn(Set<String> names);
}
