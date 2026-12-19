package com.bwms.repository;
import com.bwms.entity.Bill;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface BillRepository extends JpaRepository<Bill, Long> {
  @Query("select b from Bill b where (:q = '' or lower(b.billNo) like lower(concat('%', :q, '%'))) and (:status = '' or b.receiptStatus = :status) and (:m is null or extract(month from b.billDate) = :m) and (:y is null or extract(year from b.billDate) = :y) and (:h is null or b.hostel.id = :h)")
  Page<Bill> search(@Param("q") String q, @Param("status") String status, @Param("m") Integer m, @Param("y") Integer y, @Param("h") Long h, Pageable p);
  long countByBillNoStartingWith(String prefix);
  boolean existsByBillNo(String billNo);
}
