USE greenleaf;
ALTER TABLE trainer ADD COLUMN gender VARCHAR(45) NOT NULL DEFAULT 'Male' AFTER trainer_name;
