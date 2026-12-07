create table detenu (
    id            bigint generated always as identity primary key,
    nom           varchar(100) not null,
    prenom        varchar(100) not null,
    numero_ecrou  varchar(30)  not null,
    constraint uq_detenu_numero_ecrou unique (numero_ecrou)
);
