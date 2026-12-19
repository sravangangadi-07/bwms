package com.bwms.repository;
import com.bwms.entity.Supply;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface SupplyRepository extends JpaRepository<Supply, Long> {
  @Query("select s from Supply s where (:t is null or s.tender.id=:t) and (:h is null or s.hostel.id=:h) and (:f is null or s.supplyDate>=:f) and (:to is null or s.supplyDate<=:to)")
  Page<Supply> search(@Param("t") Long t, @Param("h") Long h, @Param("f") LocalDate f, @Param("to") LocalDate to, Pageable p);
  @Query("select s from Supply s where s.tender.id=:t and s.billId is null and s.supplyDate>=:f and s.supplyDate<=:to order by s.supplyDate")
  List<Supply> findUnbilled(@Param("t") Long t, @Param("f") LocalDate f, @Param("to") LocalDate to);
  @Query("select s from Supply s where s.tender.id=:t and s.billId is null order by s.supplyDate")
  List<Supply> findUnbilledByTender(@Param("t") Long t);
}
