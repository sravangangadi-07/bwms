package com.bwms.repository;
import com.bwms.entity.RateHistory;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface RateRepository extends JpaRepository<RateHistory, Long> {
  List<RateHistory> findAllByOrderByEffectiveFromDesc();
  List<RateHistory> findByProductIdOrderByEffectiveFromDesc(Long productId);
  RateHistory findFirstByProductIdAndTenderIsNullAndEffectiveToIsNull(Long productId);
  RateHistory findFirstByProductIdAndTenderIdAndEffectiveToIsNull(Long productId, Long tenderId);
  @Query("select r from RateHistory r where r.product.id=:p and r.tender.id=:t and r.effectiveFrom<=:d and (r.effectiveTo is null or r.effectiveTo>=:d) order by r.effectiveFrom desc")
  List<RateHistory> findApplicable(@Param("p") Long p, @Param("t") Long t, @Param("d") LocalDate d);
  @Query("select r from RateHistory r where r.product.id=:p and r.tender is null and r.effectiveFrom<=:d and (r.effectiveTo is null or r.effectiveTo>=:d) order by r.effectiveFrom desc")
  List<RateHistory> findApplicableGeneral(@Param("p") Long p, @Param("d") LocalDate d);
}
