package com.bwms.repository;
import com.bwms.entity.Tender;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface TenderRepository extends JpaRepository<Tender, Long> {
  @Query("select t from Tender t where lower(t.tenderNo) like lower(concat('%', :q, '%')) and (:status = '' or t.status = :status)")
  Page<Tender> search(@Param("q") String q, @Param("status") String status, Pageable p);
}
