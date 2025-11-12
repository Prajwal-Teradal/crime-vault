-- SIMPLE SQL script to fix foreign key constraint
-- Run this in MySQL Workbench or command line

USE crimevault;

-- Drop the old constraint (replace with actual constraint name if different)
ALTER TABLE `crime_cases` DROP FOREIGN KEY `FKsxt4e9dhcvquey3xv5buirag4`;

-- Recreate with correct table name
ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;

