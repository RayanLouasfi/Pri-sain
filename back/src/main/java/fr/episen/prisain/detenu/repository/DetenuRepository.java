package fr.episen.prisain.detenu.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetenuRepository extends JpaRepository<Detenu, Long> {

    boolean existsByNumeroEcrou(String numeroEcrou);

    List<Detenu> findAllByOrderByNomAscPrenomAsc();
}
