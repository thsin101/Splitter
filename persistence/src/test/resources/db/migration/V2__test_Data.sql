insert into gruppe (id, name, geschlossen)
values (1, 'gruppe1', false);

insert into gruppe (id, name, geschlossen)
values (2, 'gruppe2', false);

insert into person (name, gruppe, gruppe_key)
values ('peter', 1, 1);

insert into person (name, gruppe, gruppe_key)
values ('peter', 2, 1);

insert into person (name, gruppe, gruppe_key)
values ('olga', 1, 2);

insert into ausgabe (id,zahler, gruppe, gruppe_key, betrag, aktivitaet)
values (1,'olga', 1, 1, 22,'Essen');

insert into ausgabe (id,zahler, gruppe, gruppe_key, betrag, aktivitaet)
values (2,'olga', 1, 2, 33,'saufen');

insert into empfaenger (name, ausgabe, ausgabe_key)
values ( 'peter',1, 1);

insert into empfaenger (name, ausgabe, ausgabe_key)
values ( 'peter',2, 1);

insert into empfaenger (name, ausgabe, ausgabe_key)
values ( 'olga',2, 2);