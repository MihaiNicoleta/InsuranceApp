-- Countries
INSERT INTO country(name) VALUES ('Romania');
INSERT INTO country(name) VALUES ('Bulgaria');

-- Counties
INSERT INTO county(country_id, name)
VALUES (
           (SELECT id FROM country WHERE name = 'Romania'),
           'Cluj'
       );

INSERT INTO county(country_id, name)
VALUES (
           (SELECT id FROM country WHERE name = 'Romania'),
           'Bihor'
       );

INSERT INTO county(country_id, name)
VALUES (
           (SELECT id FROM country WHERE name = 'Bulgaria'),
           'Sofia'
       );

-- Cities
-- Cluj county
INSERT INTO city(county_id, name)
VALUES (
           (SELECT c.id
            FROM county c
                     JOIN country co ON co.id = c.country_id
            WHERE c.name = 'Cluj' AND co.name = 'Romania'),
           'Cluj-Napoca'
       );

INSERT INTO city(county_id, name)
VALUES (
           (SELECT c.id
            FROM county c
                     JOIN country co ON co.id = c.country_id
            WHERE c.name = 'Cluj' AND co.name = 'Romania'),
           'Turda'
       );

-- Bihor county
INSERT INTO city(county_id, name)
VALUES (
           (SELECT c.id
            FROM county c
                     JOIN country co ON co.id = c.country_id
            WHERE c.name = 'Bihor' AND co.name = 'Romania'),
           'Oradea'
       );

-- Sofia county
INSERT INTO city(county_id, name)
VALUES (
           (SELECT c.id
            FROM county c
                     JOIN country co ON co.id = c.country_id
            WHERE c.name = 'Sofia' AND co.name = 'Bulgaria'),
           'Sofia'
       );
