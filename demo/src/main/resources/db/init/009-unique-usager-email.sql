CREATE UNIQUE INDEX IF NOT EXISTS usager_email_lower_unique_idx
    ON usager (LOWER(mail));
