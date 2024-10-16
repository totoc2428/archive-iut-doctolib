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
    constraint fk_user_client foreign key (client) references users(e_mail)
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

-- On ne veut plus de fk_slot pour meeting => on veut qu'un meeting soit borner sur un slot.
-- Fonction pour vérifier si le créneau de meeting est bien compris dans le slot
CREATE OR REPLACE FUNCTION check_meeting_within_slot()
RETURNS TRIGGER AS $$--debut de la fonction
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM slots
        WHERE staff = NEW.staff
        AND date = NEW.date
        AND NEW.start_hour >= start_hour
        AND NEW.end_hour <= end_hour
    ) THEN
        RAISE EXCEPTION 'Le créneau de meeting ne correspond pas à un slot disponible pour le membre du personnel %.', NEW.staff;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;--fin de la fonction [$$]

-- Déclencheur à l'insertion de données dès que l'on ajoutera un meeting. 
DROP TRIGGER IF EXISTS check_meeting_slot_trigger ON meetings;
CREATE TRIGGER check_meeting_slot_trigger
BEFORE INSERT OR UPDATE ON meetings
FOR EACH ROW
EXECUTE FUNCTION check_meeting_within_slot();

-- données d'init
--user
INSERT INTO users (name, forname, e_mail, password, is_staff) VALUES-- le hash correspond à 'pwd'
('Coudé', 'Charles', 'charles.coude.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', true),
('Antoine', 'Gaienier', 'antoine.gaienier.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', true),
('Paul', 'Cancel', 'paul.cancel.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false),
('Théo', 'Vienne', 'theo.vienne.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false),
('Raphaël', 'Pladys', 'raphael.pladys.etu@univ-lille.fr', 'a1159e9df3670d549d04524532629f5477ceb7deec9b45e47e8c009506ecb2c8', false); 

-- On teste des truc itératifs en sql on est fou ou qoi là
DO $$--début de fonction
DECLARE--Déclaration des variable dans la fonction ( genre on veut le début la fin et tout.)
    current_date_value DATE;
    start_hour_value TIME := '09:00';
    lunch_start_value TIME := '12:00';
    lunch_end_value TIME := '14:00';
    end_hour_value TIME := '18:00';
    staff_email_value VARCHAR(50);
BEGIN
    FOR current_date_value IN 
        SELECT date FROM generate_series(DATE '2024-01-01', DATE '2027-12-31', INTERVAL '1 day') AS date
    LOOP
        IF EXTRACT(DOW FROM current_date_value) BETWEEN 1 AND 5 THEN
            FOR staff_email_value IN 
                SELECT 'charles.coude.etu@univ-lille.fr' 
                UNION ALL 
                SELECT 'antoine.gaienier.etu@univ-lille.fr' 
            LOOP
                -- Matin : 09:00 - 12:00 [ On veut une pause le midi #france]
                INSERT INTO slots (staff, date, start_hour, end_hour)
                VALUES (staff_email_value, current_date_value, start_hour_value, lunch_start_value)
                ON CONFLICT (staff, date, start_hour, end_hour) DO NOTHING; -- Après plusieurs problème mdr ( vive la sauvgarde)

                -- Après-midi : 14:00 - 18:00
                INSERT INTO slots (staff, date, start_hour, end_hour)
                VALUES (staff_email_value, current_date_value, lunch_end_value, end_hour_value)
                ON CONFLICT (staff, date, start_hour, end_hour) DO NOTHING; -- la la on ne touche pas quand ça marche
            END LOOP;
        END IF;
    END LOOP;
END $$;--fin de fonction

-- Générer des meetings pour les slots disponibles, en laissant des trous
DO $$ 
DECLARE
    current_date DATE;
    start_hour_value TIME;
    end_hour_value TIME;
    staff_email VARCHAR(50);
    client_email VARCHAR(50);
BEGIN
    FOR current_date, staff_email, start_hour_value, end_hour_value IN 
        SELECT date, staff, start_hour, end_hour
        FROM slots
        WHERE date BETWEEN DATE '2024-01-01' AND DATE '2027-12-31'
        AND EXTRACT(DOW FROM date) BETWEEN 1 AND 5  -- Lundi à vendredi
        ORDER BY date, staff, start_hour
    LOOP
        -- Utiliser un random pour insérer des meetings dans certains slots
        IF random() > 0.4 THEN  -- Ajuster ce seuil pour contrôler le nombre de trous (ici ~ 60% de remplissage) [20% si fonctionaire]
            -- Choisir un client aléatoire
            client_email := (SELECT e_mail FROM users WHERE is_staff = false ORDER BY random() LIMIT 1);
            
            -- Insérer un meeting pour le slot pris
            INSERT INTO meetings (client, staff, date, start_hour, end_hour)
            VALUES (client_email, staff_email, current_date, start_hour_value, end_hour_value)
            ON CONFLICT DO NOTHING; -- Si ça marche ne touche pas ! [ pas ecraser les meeting entre eux sinon caca]
        END IF;
    END LOOP;
END $$;
