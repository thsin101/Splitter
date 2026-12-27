insert into gruppe (id, name, geschlossen)
values (1, 'gruppe1', false);

insert into gruppe (id, name, geschlossen)
values (2, 'gruppe2', false);

insert into gruppe (id, name, geschlossen)
values (3, 'gruppe3', false);

insert into person (name, gruppe, gruppe_key)
values ('peter', 1, 1);

insert into person (name, gruppe, gruppe_key)
values ('olga', 1, 2);

insert into person (name, gruppe, gruppe_key)
values ('katja', 1, 3);

insert into person (name, gruppe, gruppe_key)
values ('peter', 2, 1);

insert into person (name, gruppe, gruppe_key)
values ('katja', 3, 1);