-- Vérifier que les relations fonctionnent.
-- Résultat attendu : deux lignes,
--   Dune      / Frank Herbert / Science-fiction
--   Fondation / Isaac Asimov  / Science-fiction

SELECT b.id, b.title, b.publication_year,
       a.id AS author_id, a.name AS author_name,
       t.id AS theme_id, t.name AS theme_name
FROM book b
JOIN author a ON a.id = b.author_id
JOIN theme t ON t.id = b.theme_id
ORDER BY b.title;
