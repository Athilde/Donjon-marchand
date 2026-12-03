package fr.epsi.donjon_marchand.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.epsi.donjon_marchand.entity.Objet;

public interface ObjetRepository extends JpaRepository<Objet, Long> {
}
