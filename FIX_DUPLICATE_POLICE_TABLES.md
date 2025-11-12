# Fix Duplicate Police Officer Tables

## Problem
You have **two tables**:
- `police_officer` (singular) - 1 record
- `police_officers` (plural) - 3 records

Your code uses `police_officers` (plural), but the foreign key constraint is pointing to `police_officer` (singular).

## Solution: Run Migration Script

### Quick Fix (Recommended)

Run this SQL script in MySQL:

```sql
USE crimevault;

-- Step 1: Migrate data from police_officer to police_officers (if not exists)
INSERT IGNORE INTO police_officers (id, name, officer_rank, station, contact_number)
SELECT id, name, officer_rank, station, contact_number
FROM police_officer;

-- Step 2: Drop old foreign key constraint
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
DROP TABLE IF EXISTS `police_officer`;
```

### Step-by-Step Instructions

1. **Open MySQL Workbench or command line**

2. **Run the migration script** (`migrate_police_officer_simple.sql`)

3. **Verify the results**:
   ```sql
   -- Check that constraint points to police_officers
   SELECT REFERENCED_TABLE_NAME 
   FROM information_schema.KEY_COLUMN_USAGE 
   WHERE TABLE_SCHEMA = 'crimevault' 
   AND TABLE_NAME = 'crime_cases' 
   AND COLUMN_NAME = 'officer_id';
   ```
   Should return: `police_officers`

4. **Verify all officers are in police_officers**:
   ```sql
   SELECT * FROM police_officers;
   ```

5. **Check that crime_cases can reference officers**:
   ```sql
   SELECT c.id, c.title, c.officer_id, p.name as officer_name
   FROM crime_cases c
   LEFT JOIN police_officers p ON c.officer_id = p.id;
   ```

6. **Restart your Spring Boot application**

7. **Test adding a new crime case** - it should work now!

## What This Script Does

1. ✅ Migrates any data from `police_officer` to `police_officers` (avoids duplicates)
2. ✅ Drops the incorrect foreign key constraint
3. ✅ Creates new foreign key constraint pointing to `police_officers`
4. ✅ Removes the duplicate `police_officer` table

## After Migration

- ✅ Only `police_officers` table will exist
- ✅ All foreign keys will point to `police_officers`
- ✅ Your application will work correctly
- ✅ No more constraint errors

## Verification Checklist

- [ ] Migration script ran successfully
- [ ] Foreign key constraint shows `police_officers` as referenced table
- [ ] All officer data is in `police_officers` table
- [ ] `police_officer` table is dropped
- [ ] Application restarted
- [ ] Can add new crime cases successfully

