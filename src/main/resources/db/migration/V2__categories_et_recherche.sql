INSERT INTO categories (name, description) VALUES
    ('Ménage', 'Entretien du logement, repassage, vitres'),
    ('Jardinage', 'Tonte, taille, entretien du jardin'),
    ('Bricolage', 'Montage de meubles et petits travaux')
ON CONFLICT (name) DO NOTHING;

CREATE INDEX IF NOT EXISTS idx_professionals_city ON professionals (lower(city));
CREATE INDEX IF NOT EXISTS idx_services_professional ON services (professional_id);
CREATE INDEX IF NOT EXISTS idx_services_category ON services (category_id);
