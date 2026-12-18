-- US1 · Visualiser la carte : bâtiment, étages, zones, cellules, et affectation d'un détenu à une cellule.

create table batiment (
    id       bigint generated always as identity primary key,
    nom      varchar(100) not null,
    adresse  varchar(255)
);

create table etage (
    id           bigint generated always as identity primary key,
    batiment_id  bigint       not null references batiment (id),
    numero       integer      not null,
    plan_url     varchar(255) not null,
    constraint uq_etage_batiment_numero unique (batiment_id, numero)
);

create table zone (
    id        bigint generated always as identity primary key,
    etage_id  bigint       not null references etage (id),
    nom       varchar(100) not null,
    type      varchar(30)  not null,
    constraint uq_zone_etage_nom unique (etage_id, nom)
);

create table cellule (
    id          bigint generated always as identity primary key,
    zone_id     bigint           not null references zone (id),
    numero      varchar(20)      not null,
    position_x  double precision not null,
    position_y  double precision not null,
    constraint uq_cellule_zone_numero unique (zone_id, numero)
);

-- Un détenu est affecté à au plus une cellule ; une cellule accueille zéro ou plusieurs détenus.
alter table detenu add column cellule_id bigint references cellule (id);

create index ix_zone_etage on zone (etage_id);
create index ix_cellule_zone on cellule (zone_id);
create index ix_detenu_cellule on detenu (cellule_id);
