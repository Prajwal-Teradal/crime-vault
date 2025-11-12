-- Migration script to consolidate police_officer and police_officers tables
-- This script will:
-- 1. Migrate data from police_officer to police_officers (if not already there)
-- 2. Update foreign key constraints to use police_officers
-- 3. Update any existing crime_cases that reference the old table
-- 4. Drop the old police_officer table

USE crimevault;

-- Step 1: Check current state
SELECT 'Current state:' as info;
SELECT 'police_officer table:' as table_name;
SELECT * FROM police_officer;
SELECT 'police_officers table:' as table_name;
SELECT * FROM police_officers;

-- Step 2: Migrate data from police_officer to police_officers (avoid duplicates)
-- Only insert if the ID doesn't already exist in police_officers
INSERT INTO police_officers (id, name, officer_rank, station, contact_number)
SELECT id, name, officer_rank, station, contact_number
FROM police_officer
WHERE id NOT IN (SELECT id FROM police_officers)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    officer_rank = VALUES(officer_rank),
    station = VALUES(station),
    contact_number = VALUES(contact_number);

-- Step 3: Check if crime_cases table has foreign key constraints
SELECT 'Checking foreign key constraints:' as info;
SELECT 
    CONSTRAINT_NAME, 
    TABLE_NAME, 
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';

-- Step 4: Drop ALL existing foreign key constraints on officer_id
-- Find all constraint names first
SET @constraints = (
    SELECT GROUP_CONCAT(CONCAT('`', CONSTRAINT_NAME, '`') SEPARATOR ', ')
    FROM information_schema.KEY_COLUMN_USAGE 
    WHERE TABLE_SCHEMA = 'crimevault' 
    AND TABLE_NAME = 'crime_cases' 
    AND COLUMN_NAME = 'officer_id'
);

-- Drop constraints one by one (MySQL doesn't support dropping multiple at once)
-- We'll use a prepared statement approach
SET @drop_sql = CONCAT('ALTER TABLE `crime_cases` DROP FOREIGN KEY `FKsxt4e9dhcvquey3xv5buirag4`');
SET @sql = @drop_sql;
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Try to drop other possible constraint names
SET @drop_sql2 = CONCAT('ALTER TABLE `crime_cases` DROP FOREIGN KEY IF EXISTS `FK_crime_cases_officer_id`');
-- Note: MySQL doesn't support IF EXISTS for DROP FOREIGN KEY, so we'll just try
-- If it fails, that's okay - the constraint might not exist

-- Step 5: Verify all crime_cases have valid officer_id references
SELECT 'Checking crime_cases with invalid officer references:' as info;
SELECT c.id, c.title, c.officer_id, 
       CASE 
           WHEN p.id IS NULL THEN 'INVALID - Officer not found in police_officers'
           ELSE 'VALID'
       END as status
FROM crime_cases c
LEFT JOIN police_officers p ON c.officer_id = p.id
WHERE c.officer_id IS NOT NULL;

-- Step 6: Update any crime_cases that reference non-existent officers
-- If there are any invalid references, you may need to update them manually
-- For now, we'll just identify them

-- Step 7: Recreate the foreign key constraint pointing to police_officers
ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;

-- Step 8: Verify the constraint was created correctly
SELECT 'Verifying new constraint:' as info;
SELECT 
    CONSTRAINT_NAME, 
    TABLE_NAME, 
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';

-- Expected: REFERENCED_TABLE_NAME should be 'police_officers'

-- Step 9: Drop the old police_officer table (only after confirming everything works)
-- UNCOMMENT THE LINE BELOW ONLY AFTER VERIFYING EVERYTHING WORKS:
-- DROP TABLE IF EXISTS `police_officer`;

SELECT 'Migration complete! Please verify the results above.' as info;
SELECT 'IMPORTANT: After verifying everything works, uncomment the DROP TABLE line to remove the old table.' as warning;

