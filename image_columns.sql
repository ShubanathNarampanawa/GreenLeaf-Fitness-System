USE greenleaf;
-- Photo columns must allow "no photo" (NULL). The program also does this automatically on first use.
ALTER TABLE staff   MODIFY COLUMN image        LONGBLOB NULL;
ALTER TABLE trainer MODIFY COLUMN profile_img  LONGBLOB NULL;
ALTER TABLE member  MODIFY COLUMN member_image LONGBLOB NULL;
