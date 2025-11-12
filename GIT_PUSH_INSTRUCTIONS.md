# How to Push Changes to GitHub

## Step-by-Step Instructions

### 1. Check Current Status
```bash
git status
```

### 2. Add All Changes
```bash
# Add all modified and new files
git add .

# Or add specific files if you prefer:
git add src/
git add *.md
git add *.sql
```

### 3. Commit Changes
```bash
git commit -m "Add advanced features: search/filter, file uploads, foreign key fixes

- Added comprehensive search and filter functionality across all entities
- Implemented file upload support for criminals, victims, evidence, and court hearings
- Fixed foreign key constraint issues with police_officers table
- Added case detail view with linked entities
- Enhanced court hearing module with case outcome and PDF uploads
- Improved error handling and validation throughout
- Added migration scripts to fix duplicate police_officer tables"
```

### 4. Push to GitHub
```bash
git push origin main
```

## Alternative: If You Want to Review Changes First

### See what will be committed:
```bash
git status
git diff --staged
```

### If you want to exclude certain files:
```bash
# Remove from staging (but keep the file)
git reset HEAD <filename>
```

## Important Notes

- The `uploads/` directory is now in `.gitignore` - uploaded files won't be committed
- `application.properties` is already ignored (contains sensitive data)
- All code changes, documentation, and SQL scripts will be committed

## If You Get Errors

### If you need to pull first:
```bash
git pull origin main
# Resolve any conflicts if they occur
git push origin main
```

### If you need to force push (use with caution):
```bash
git push origin main --force
```

## Verify Your Push

After pushing, check your GitHub repository to confirm all changes are there.

