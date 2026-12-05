BEGIN;

UPDATE exemplaire
SET etat = 'en rayon'
WHERE LOWER(BTRIM(etat)) = 'abimé';

UPDATE exemplaire
SET etat = LOWER(BTRIM(etat))
WHERE etat <> LOWER(BTRIM(etat));

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'exemplaire_etat_check'
          AND conrelid = 'exemplaire'::regclass
    ) THEN
        ALTER TABLE exemplaire
            ADD CONSTRAINT exemplaire_etat_check
            CHECK (etat IN ('en rayon', 'emprunté'));
    END IF;
END
$$;

COMMIT;
