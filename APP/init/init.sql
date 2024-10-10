DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS slots;
DROP TABLE IF EXISTS meetings;


CREATE TABLE users(
    name varchar(30),
    forname varchar(30),
    e_mail varchar(50) primary key,
    password char(64),
    is_staff boolean,
    CHECK (e_mail ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Z]{2,}$'),/* verifier que c'est bien un mail [~ == postgres regex] */
    CHECK (password ~ '^[a-fA-F0-9]{64}$')/* vérifier que c'est bien un hash ( résultat de sha256 ) [ sécurité pas de mot passe en clair ] )*/
);

CREATE TABLE slots(
    staff varchar(50),
    date date,
    start_hour hour,
    end_hour hour,
    nb_places int,
    constraint pk_slot as primary key (staff,date, start_hour, end_hour),
    constraint fk_user_staff as foreign key (staff) references users(e_mail),
    constraint check_staff_is_staff CHECK (
        (SELECT is_staff FROM users WHERE e_mail = meetings.staff) = true
    )/*deportation de la fonction comme une contrainte pas de nécésité de la déclaré hors de la table.*/
);

CREATE TABLE meetings(
    client varchar(50),
    date date,
    start_hour hour,
    end_hour hour
    constraint pk_meeting as primary key (client, staff, date, start_hour,end_hour),
    constraint fk_user_client as foreign key (client) references users(e_mail),
    constraint fk_slots as foreign key (date,start_hour,end_hour) references slots(date,start_hour,end_hour),

);


INSERT INTO users VALUES ('Coudé','Charles','charles.coude.etu@univ-lille.fr','a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8',true);
INSERT INTO users VALUES ('Antoine','Gaienier','antoine.gaienier.etu@univ-lille.fr','a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8',true);
INSERT INTO users VALUES ('Paul','Cancel','paul.cancel.etu@univ-lille.fr','a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8',false);
INSERT INTO users VALUES ('Théo','Vienne','theo.vienne.etu@univ-lille.fr','a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8',false);
INSERT INTO users VALUES ('Raphaël','Pladys','raphael.pladys.etu@univ-lille.fr','a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8',false);