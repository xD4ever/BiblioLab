-- BiblioLab : 6 thèmes et 50 livres de littérature francophone, pour remplir le catalogue
-- et voir la pagination (10 livres par page → 6 pages avec Dune et Fondation).
-- À exécuter après 01-creation-et-donnees.sql, dans la base bibliolab (pgAdmin : Query Tool).
-- Le script peut être relancé : il n'ajoute que ce qui manque, sans créer de doublons.
-- Les auteurs et les thèmes sont retrouvés par leur nom : aucun id n'est écrit en dur.

-- 1. Thèmes (le nom est UNIQUE : un thème déjà présent est ignoré).
INSERT INTO theme (name)
VALUES ('Roman'),
       ('Policier'),
       ('Fantastique'),
       ('Poésie'),
       ('Théâtre'),
       ('Jeunesse')
ON CONFLICT (name) DO NOTHING;

-- 2. Auteurs (le nom n'est pas unique, homonymes possibles : on vérifie avant d'insérer).
INSERT INTO author (name)
SELECT v.name
FROM (VALUES ('Victor Hugo'),
             ('Gustave Flaubert'),
             ('Stendhal'),
             ('Honoré de Balzac'),
             ('Émile Zola'),
             ('Guy de Maupassant'),
             ('Albert Camus'),
             ('Alexandre Dumas'),
             ('Marcel Proust'),
             ('Louis-Ferdinand Céline'),
             ('Marguerite Duras'),
             ('Françoise Sagan'),
             ('Madame de La Fayette'),
             ('Gaston Leroux'),
             ('Maurice Leblanc'),
             ('Georges Simenon'),
             ('Pierre Souvestre et Marcel Allain'),
             ('Jean-Christophe Grangé'),
             ('Pierre Lemaitre'),
             ('Jules Verne'),
             ('Pierre Boulle'),
             ('René Barjavel'),
             ('Bernard Werber'),
             ('Prosper Mérimée'),
             ('Charles Baudelaire'),
             ('Guillaume Apollinaire'),
             ('Jacques Prévert'),
             ('Pierre Corneille'),
             ('Molière'),
             ('Edmond Rostand'),
             ('Samuel Beckett'),
             ('Eugène Ionesco'),
             ('Antoine de Saint-Exupéry'),
             ('René Goscinny'),
             ('Michel Tournier')) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM author a WHERE a.name = v.name);

-- 3. Livres : titre, année de première publication, auteur et thème désignés par leur nom.
INSERT INTO book (title, publication_year, author_id, theme_id)
SELECT v.title,
       v.publication_year,
       (SELECT min(a.id) FROM author a WHERE a.name = v.author_name),
       (SELECT t.id FROM theme t WHERE t.name = v.theme_name)
FROM (VALUES
        -- Roman
        ('Les Misérables', 1862, 'Victor Hugo', 'Roman'),
        ('Notre-Dame de Paris', 1831, 'Victor Hugo', 'Roman'),
        ('Madame Bovary', 1857, 'Gustave Flaubert', 'Roman'),
        ('Le Rouge et le Noir', 1830, 'Stendhal', 'Roman'),
        ('Le Père Goriot', 1835, 'Honoré de Balzac', 'Roman'),
        ('Germinal', 1885, 'Émile Zola', 'Roman'),
        ('L''Assommoir', 1877, 'Émile Zola', 'Roman'),
        ('Bel-Ami', 1885, 'Guy de Maupassant', 'Roman'),
        ('L''Étranger', 1942, 'Albert Camus', 'Roman'),
        ('La Peste', 1947, 'Albert Camus', 'Roman'),
        ('Les Trois Mousquetaires', 1844, 'Alexandre Dumas', 'Roman'),
        ('Le Comte de Monte-Cristo', 1844, 'Alexandre Dumas', 'Roman'),
        ('Du côté de chez Swann', 1913, 'Marcel Proust', 'Roman'),
        ('Voyage au bout de la nuit', 1932, 'Louis-Ferdinand Céline', 'Roman'),
        ('L''Amant', 1984, 'Marguerite Duras', 'Roman'),
        ('Bonjour tristesse', 1954, 'Françoise Sagan', 'Roman'),
        ('La Princesse de Clèves', 1678, 'Madame de La Fayette', 'Roman'),
        -- Policier
        ('Le Mystère de la chambre jaune', 1907, 'Gaston Leroux', 'Policier'),
        ('Le Parfum de la dame en noir', 1908, 'Gaston Leroux', 'Policier'),
        ('Arsène Lupin, gentleman-cambrioleur', 1907, 'Maurice Leblanc', 'Policier'),
        ('L''Aiguille creuse', 1909, 'Maurice Leblanc', 'Policier'),
        ('Pietr le Letton', 1931, 'Georges Simenon', 'Policier'),
        ('Le Chien jaune', 1931, 'Georges Simenon', 'Policier'),
        ('Maigret tend un piège', 1955, 'Georges Simenon', 'Policier'),
        ('Fantômas', 1911, 'Pierre Souvestre et Marcel Allain', 'Policier'),
        ('Les Rivières pourpres', 1998, 'Jean-Christophe Grangé', 'Policier'),
        ('Travail soigné', 2006, 'Pierre Lemaitre', 'Policier'),
        -- Science-fiction (thème créé par 01-creation-et-donnees.sql)
        ('Voyage au centre de la Terre', 1864, 'Jules Verne', 'Science-fiction'),
        ('De la Terre à la Lune', 1865, 'Jules Verne', 'Science-fiction'),
        ('Vingt mille lieues sous les mers', 1870, 'Jules Verne', 'Science-fiction'),
        ('La Planète des singes', 1963, 'Pierre Boulle', 'Science-fiction'),
        ('Ravage', 1943, 'René Barjavel', 'Science-fiction'),
        ('La Nuit des temps', 1968, 'René Barjavel', 'Science-fiction'),
        ('Les Fourmis', 1991, 'Bernard Werber', 'Science-fiction'),
        -- Fantastique
        ('Le Horla', 1887, 'Guy de Maupassant', 'Fantastique'),
        ('Le Fantôme de l''Opéra', 1910, 'Gaston Leroux', 'Fantastique'),
        ('La Peau de chagrin', 1831, 'Honoré de Balzac', 'Fantastique'),
        ('La Vénus d''Ille', 1837, 'Prosper Mérimée', 'Fantastique'),
        -- Poésie
        ('Les Fleurs du mal', 1857, 'Charles Baudelaire', 'Poésie'),
        ('Alcools', 1913, 'Guillaume Apollinaire', 'Poésie'),
        ('Les Contemplations', 1856, 'Victor Hugo', 'Poésie'),
        ('Paroles', 1946, 'Jacques Prévert', 'Poésie'),
        -- Théâtre
        ('Le Cid', 1637, 'Pierre Corneille', 'Théâtre'),
        ('Le Misanthrope', 1666, 'Molière', 'Théâtre'),
        ('Cyrano de Bergerac', 1897, 'Edmond Rostand', 'Théâtre'),
        ('En attendant Godot', 1952, 'Samuel Beckett', 'Théâtre'),
        ('Rhinocéros', 1959, 'Eugène Ionesco', 'Théâtre'),
        -- Jeunesse
        ('Le Petit Prince', 1943, 'Antoine de Saint-Exupéry', 'Jeunesse'),
        ('Le Petit Nicolas', 1960, 'René Goscinny', 'Jeunesse'),
        ('Vendredi ou la Vie sauvage', 1971, 'Michel Tournier', 'Jeunesse')
     ) AS v(title, publication_year, author_name, theme_name)
WHERE NOT EXISTS (SELECT 1
                  FROM book b
                  JOIN author a ON a.id = b.author_id
                  WHERE b.title = v.title AND a.name = v.author_name);

-- Vérification : nombre de livres par thème (52 au total avec Dune et Fondation).
SELECT t.name AS theme, count(b.id) AS livres
FROM theme t
LEFT JOIN book b ON b.theme_id = t.id
GROUP BY t.name
ORDER BY t.name;
