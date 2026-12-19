package com.bwms.repository;
import com.bwms.entity.SupplyItem;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface SupplyItemRepository extends JpaRepository<SupplyItem, Long> {
  @Query("select si.product.id, sum(si.quantity) from SupplyItem si where si.supply.tender.id=:t group by si.product.id")
  List<Object[]> usage(@Param("t") Long t);
}
