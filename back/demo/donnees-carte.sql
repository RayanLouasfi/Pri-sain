-- Données FICTIVES de démonstration pour la US1 (carte). Uniquement pour une base locale ou de démo.
-- À lancer une seule fois, après le démarrage du back (migrations V1 et V2 appliquées) :
--   docker compose exec -T db psql -U prisain -d prisain < back/demo/donnees-carte.sql

insert into batiment (nom, adresse) values ('Centre de démonstration', 'Adresse fictive');

insert into etage (batiment_id, numero, plan_url)
select id, 1, '/plans/etage-1.svg' from batiment where nom = 'Centre de démonstration';
insert into etage (batiment_id, numero, plan_url)
select id, 2, '/plans/etage-2.svg' from batiment where nom = 'Centre de démonstration';

insert into zone (etage_id, nom, type) select id, 'Aile A', 'AILE' from etage where numero = 1;
insert into zone (etage_id, nom, type) select id, 'Aile B', 'AILE' from etage where numero = 1;
insert into zone (etage_id, nom, type) select id, 'Infirmerie', 'INFIRMERIE' from etage where numero = 1;
insert into zone (etage_id, nom, type) select id, 'Aile C', 'AILE' from etage where numero = 2;

-- Coordonnées sur un plan de 1000 x 600.
insert into cellule (zone_id, numero, position_x, position_y)
select z.id, v.numero, v.x, v.y
from zone z
join (values ('Aile A', 'A-101', 120.0, 120.0), ('Aile A', 'A-102', 240.0, 120.0), ('Aile A', 'A-103', 360.0, 120.0),
             ('Aile B', 'B-101', 120.0, 420.0), ('Aile B', 'B-102', 240.0, 420.0),
             ('Infirmerie', 'I-01', 780.0, 300.0),
             ('Aile C', 'C-201', 200.0, 300.0), ('Aile C', 'C-202', 400.0, 300.0))
     as v (zone, numero, x, y) on v.zone = z.nom;

insert into detenu (nom, prenom, numero_ecrou, cellule_id)
select v.nom, v.prenom, v.numero_ecrou, c.id
from cellule c
join (values ('Durand', 'Marc', 'DEMO-001', 'A-101'), ('Lefèvre', 'Hugo', 'DEMO-002', 'A-102'),
             ('Moreau', 'Théo', 'DEMO-003', 'B-101'), ('Garnier', 'Louis', 'DEMO-004', 'I-01'),
             ('Roux', 'Nathan', 'DEMO-005', 'C-201'))
     as v (nom, prenom, numero_ecrou, cellule) on v.cellule = c.numero;
