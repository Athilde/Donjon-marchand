package fr.epsi.donjon_marchand.repository;

import fr.epsi.donjon_marchand.entity.PurchaseLine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseLineRepository extends JpaRepository<PurchaseLine, Long> {
    boolean existsByItem_Id(Long itemId);
}
