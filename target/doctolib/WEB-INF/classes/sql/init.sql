DROP TABLE IF EXISTS meetings CASCADE;
DROP TABLE IF EXISTS slots CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE IF NOT EXISTS users (
    name varchar(30),
    forname varchar(30),
    e_mail varchar(50) primary key,
    password char(64),
    is_staff boolean,
    CHECK (e_mail ~ '@'), -- Verifier que c'est bien un mail [~ == postgres regex] */
    CHECK (password ~ '^[a-fA-F0-9]{64}$') /* Vérifier que c'est bien un hash [ sécurité == pas de mot passe en clair ]*/
);

CREATE TABLE IF NOT EXISTS slots (
    staff varchar(50),
    date date,
    start_hour time,
    end_hour time,
    nb_places int,
    constraint pk_slot primary key (staff, date, start_hour, end_hour),
    constraint fk_user_staff foreign key (staff) references users(e_mail)
);

CREATE TABLE IF NOT EXISTS meetings (
    client varchar(50),
    staff varchar(50),
    date date,
    start_hour time,
    end_hour time,
    constraint pk_meeting primary key (client, staff, date, start_hour, end_hour),
    constraint fk_user_client foreign key (client) references users(e_mail),
    constraint fk_slots foreign key (staff, date, start_hour, end_hour) references slots(staff, date, start_hour, end_hour)
);

-- Fonction pour vérifier si le staff est bien un membre du personnel
CREATE OR REPLACE FUNCTION check_staff_is_staff()
RETURNS TRIGGER AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM users 
        WHERE e_mail = NEW.staff 
        AND is_staff = true
    ) THEN
        RAISE EXCEPTION 'Le membre du personnel n''est pas autorisé.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Déclencheur pour vérifier si staff est bien staff [ admin ] quand on ajoute un rdv.
DROP TRIGGER IF EXISTS check_staff_trigger ON slots;
CREATE TRIGGER check_staff_trigger
BEFORE INSERT OR UPDATE ON slots
FOR EACH ROW
EXECUTE FUNCTION check_staff_is_staff();

-- données d'init
INSERT INTO users (name, forname, e_mail, password, is_staff) VALUES 
('Coudé', 'Charles', 'charles.coude.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', true),
('Antoine', 'Gaienier', 'antoine.gaienier.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', true),
('Paul', 'Cancel', 'paul.cancel.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false),
('Théo', 'Vienne', 'theo.vienne.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false),
('Raphaël', 'Pladys', 'raphael.pladys.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false); 