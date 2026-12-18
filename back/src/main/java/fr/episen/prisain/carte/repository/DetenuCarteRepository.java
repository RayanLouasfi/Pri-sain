package fr.episen.prisain.carte.repository;

import fr.episen.prisain.detenu.repository.Detenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Lectures des détenus pour la carte : chaque détenu est chargé avec sa cellule, sa zone et son étage. */
public interface DetenuCarteRepository extends JpaRepository<Detenu, Long> {

    @Query("""
            select d from Detenu d
            join fetch d.cellule c
            join fetch c.zone z
            where z.etage.id = :etageId
            order by d.nom, d.prenom""")
    List<Detenu> findPlacesSurEtage(@Param("etageId") Long etageId);

    @Query("""
            select d from Detenu d
            left join fetch d.cellule c
            left join fetch c.zone z
            left join fetch z.etage e
            where lower(d.nom) like lower(concat('%', :texte, '%'))
               or lower(d.prenom) like lower(concat('%', :texte, '%'))
               or upper(d.numeroEcrou) like upper(concat('%', :texte, '%'))
            order by d.nom, d.prenom""")
    List<Detenu> rechercher(@Param("texte") String texte);

    @Query("""
            select d from Detenu d
            left join fetch d.cellule c
            left join fetch c.zone z
            left join fetch z.etage e
            where d.numeroEcrou = :numeroEcrou""")
    Optional<Detenu> findFicheParNumeroEcrou(@Param("numeroEcrou") String numeroEcrou);
}
