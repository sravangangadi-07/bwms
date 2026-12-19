package com.bwms.repository;
import com.bwms.entity.Hostel;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HostelRepository extends JpaRepository<Hostel, Long> {
  Page<Hostel> findByNameContainingIgnoreCase(String name, Pageable p);
}
