# How to Fix the Database Constraint Error

## The Problem
The error "Failed to save case. The selected police officer may not exist or there is a database constraint issue" occurs because the database foreign key constraint is pointing to the wrong table name:
- **Current (incorrect)**: References `police_officer` (singular)
- **Should be**: References `police_officers` (plural)

## Solution: Run SQL Script to Fix the Constraint

### Option 1: Simple Fix (Recommended)
1. Open MySQL Workbench or MySQL command line
2. Connect to your database
3. Run the script `fix_foreign_key_simple.sql`:

```sql
USE crimevault;

ALTER TABLE `crime_cases` DROP FOREIGN KEY `FKsxt4e9dhcvquey3xv5buirag4`;

ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;
```

### Option 2: If You Don't Know the Constraint Name
1. First, find the constraint name:
```sql
SELECT CONSTRAINT_NAME, TABLE_NAME, REFERENCED_TABLE_NAME 
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';
```

2. Then drop it using the name from the query above:
```sql
ALTER TABLE `crime_cases` DROP FOREIGN KEY `<constraint_name_from_query>`;
```

3. Recreate it:
```sql
ALTER TABLE `crime_cases` 
ADD CONSTRAINT `FK_crime_cases_officer_id` 
FOREIGN KEY (`officer_id`) 
REFERENCES `police_officers` (`id`) 
ON DELETE CASCADE;
```

### Option 3: Using Hibernate to Fix (Alternative)
If you want Hibernate to recreate the constraint automatically:

1. **Temporarily** change `application.properties`:
```properties
spring.jpa.hibernate.ddl-auto=create-drop
```
⚠️ **WARNING**: This will DELETE ALL YOUR DATA! Only use if you have a backup.

2. Start the application once (it will recreate all tables)
3. Stop the application
4. Change back to:
```properties
spring.jpa.hibernate.ddl-auto=update
```
5. Restart the application

## After Running the Fix

1. **Restart your Spring Boot application**
2. **Verify the fix worked**:
   - Try adding a new crime case
   - The error should be gone
   - Check the console logs - you should see the detailed error if something else is wrong

## Verification

After running the SQL script, verify the constraint is correct:

```sql
SELECT 
    CONSTRAINT_NAME, 
    TABLE_NAME, 
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = 'crimevault' 
AND TABLE_NAME = 'crime_cases' 
AND COLUMN_NAME = 'officer_id';
```

**Expected Result**: `REFERENCED_TABLE_NAME` should be `police_officers` (plural)

## Additional Checks

1. **Verify police officers exist**:
```sql
SELECT * FROM police_officers;
```

2. **Check existing cases**:
```sql
SELECT id, title, officer_id FROM crime_cases;
```

3. **Verify officer IDs match**:
```sql
SELECT c.id as case_id, c.title, c.officer_id, p.id as officer_exists
FROM crime_cases c
LEFT JOIN police_officers p ON c.officer_id = p.id;
```

## If the Error Persists

1. Check the application console logs - the improved error handling will show detailed error messages
2. Verify the officer ID you're trying to use actually exists in the `police_officers` table
3. Make sure you've restarted the application after running the SQL script
4. Check that the constraint was actually dropped and recreated correctly

## Prevention

The code now includes:
- ✅ Form validation requiring officer selection
- ✅ Server-side validation checking officer exists
- ✅ Better error messages with detailed logging
- ✅ Explicit foreign key constraint name in the entity

This should prevent the issue from happening again in the future.

