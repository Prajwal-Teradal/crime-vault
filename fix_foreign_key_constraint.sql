-- SQL script to fix foreign key constraint issue
-- This script fixes the foreign key constraint for crime_cases.officer_id
-- The constraint should reference police_officers table (plural), not police_officer (singular)

-- IMPORTANT: Run this script in your MySQL database to fix the constraint issue

USE crimevault;

-- Step 1: Find and drop ALL existing foreign key constraints on officer_id
-- (MySQL doesn't support IF EXISTS, so we'll use a procedure or manual check)

-- First, check what constraints exist:
-- SELECT CONSTRAINT_NAME, TABLE_NAME, REFERENCED_TABLE_NAME 
-- FROM information_schema.KEY_COLUMN_USAGE 
-- WHERE TABLE_SCHEMA = 'crimevault' 
-- AND TABLE_NAME = 'crime_cases' 
-- AND COLUMN_NAME = 'officer_id';

-- Step 2: Drop the incorrect constraint(s)
-- Replace 'FKsxt4e9dhcvquey3xv5buirag4' with the actual constraint name from above query
SET @constraint_name = 'FKsxt4e9dhcvquey3xv5buirag4';
SET @sql = CONCAT('ALTER TABLE `crime_cases` DROP FOREIGN KEY `', @constraint_name, '`');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Alternative: If you know the constraint name, use this directly:
-- ALTER TABLE `crime_cases` DROP FOREIGN KEY `FKsxt4e9dhcvquey3xv5buirag4`;

-- Step 3: Verify police_officers table exists and has data
SELECT COUNT(*) as officer_count FROM `police_officers`;

-- Step 4: Recreate the foreign key constraint with correct table reference
ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;

-- Step 5: Verify the constraint was created correctly
SELECT 
    CONSTRAINT_NAME, 
    TABLE_NAME, 
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';

-- Expected result: REFERENCED_TABLE_NAME should be 'police_officers' (plural)

-- Note: After running this script, restart your Spring Boot application.
-- Hibernate with ddl-auto=update should now work correctly.

