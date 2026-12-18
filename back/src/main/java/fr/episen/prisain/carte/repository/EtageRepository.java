package fr.episen.prisain.carte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtageRepository extends JpaRepository<Etage, Long> {

    List<Etage> findAllByOrderByNumeroAsc();
}
