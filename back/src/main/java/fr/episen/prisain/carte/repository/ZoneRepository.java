package fr.episen.prisain.carte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneRepository extends JpaRepository<Zone, Long> {

    List<Zone> findAllByEtageIdOrderByNomAsc(Long etageId);
}
