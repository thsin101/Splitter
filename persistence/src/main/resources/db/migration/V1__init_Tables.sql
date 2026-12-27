create table gruppe
(
    id serial primary key,
    name varchar(39),
    geschlossen boolean not  null
);

create table person
(
    name varchar(39) ,
    gruppe integer references gruppe(id),
    primary key(name, gruppe),
    gruppe_key integer
);
create table ausgabe
(
    id serial primary key,
    zahler varchar(39),
    gruppe integer references gruppe(id),
    gruppe_key integer,
    betrag decimal(9,2),
    aktivitaet varchar(200)
);
create table empfaenger
(
    name varchar(39),
    ausgabe integer references ausgabe(id),
    primary key (name, ausgabe),
    ausgabe_key integer
);