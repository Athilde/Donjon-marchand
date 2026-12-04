package fr.epsi.donjon_marchand.repository;

import fr.epsi.donjon_marchand.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository  extends JpaRepository<Purchase, Long> {
}
