-- SIMPLE Migration Script - Consolidate police_officer tables
-- Run this in MySQL to fix the duplicate table issue

USE crimevault;

-- Step 1: Migrate data from police_officer to police_officers (if not exists)
-- Use INSERT IGNORE to avoid errors if ID already exists
INSERT IGNORE INTO police_officers (id, name, officer_rank, station, contact_number)
SELECT id, name, officer_rank, station, contact_number
FROM police_officer;

-- Step 2: Drop old foreign key constraint (replace with actual name if different)
ALTER TABLE `crime_cases` DROP FOREIGN KEY `FKsxt4e9dhcvquey3xv5buirag4`;

-- Step 3: Create new foreign key constraint pointing to police_officers
ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;

-- Step 4: Verify constraint is correct
SELECT 
    CONSTRAINT_NAME, 
    REFERENCED_TABLE_NAME
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';
-- Should show: REFERENCED_TABLE_NAME = 'police_officers'

-- Step 5: After verifying everything works, drop the old table
-- UNCOMMENT THIS LINE ONLY AFTER TESTING:
-- DROP TABLE IF EXISTS `police_officer`;

