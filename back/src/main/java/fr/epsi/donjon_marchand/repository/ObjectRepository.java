package fr.epsi.donjon_marchand.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.epsi.donjon_marchand.entity.Object;

public interface ObjectRepository extends JpaRepository<Object, Long> {
}
