#!/bin/bash

###############################################################################
# GymBro Database Restore Script
# Restores database from backup file
###############################################################################

echo "╔════════════════════════════════════════════════════════════╗"
echo "║        GymBro Database Restore                            ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Check parameters
if [ $# -eq 0 ]; then
    echo "❌ Usage: $0 <backup_file.sql.gz>"
    echo ""
    echo "Example:"
    echo "  $0 gymbro_mygym_20240115_020000.sql.gz"
    echo ""
    echo "To list available backups:"
    echo "  ls -lh /home/gymbro/backups/"
    echo ""
    exit 1
fi

BACKUP_FILE="$1"

# Check if file exists
if [ ! -f "$BACKUP_FILE" ]; then
    echo "❌ Backup file not found: $BACKUP_FILE"
    exit 1
fi

# Collect database credentials
read -p "MySQL Username [root]: " DB_USER
DB_USER=${DB_USER:-root}

read -sp "MySQL Password: " DB_PASSWORD
echo ""

read -p "Database Name [mygym]: " DB_NAME
DB_NAME=${DB_NAME:-mygym}

echo ""
echo "📝 Restore Configuration:"
echo "  Backup file: $BACKUP_FILE"
echo "  File size: $(du -h "$BACKUP_FILE" | cut -f1)"
echo "  Database: $DB_NAME"
echo "  User: $DB_USER"
echo ""

echo "⚠️  WARNING: This will OVERWRITE the existing database!"
echo ""
read -p "Continue? Type 'YES' to proceed: " CONFIRM

if [ "$CONFIRM" != "YES" ]; then
    echo "Restore cancelled."
    exit 0
fi

echo ""
echo "📂 Creating backup of current database before restore..."

CURRENT_BACKUP="/tmp/gymbro_${DB_NAME}_backup_before_restore_$(date +%Y%m%d_%H%M%S).sql.gz"

mysqldump -u"$DB_USER" -p"$DB_PASSWORD" \
    --single-transaction \
    --quick \
    --lock-tables=false \
    "$DB_NAME" | gzip > "$CURRENT_BACKUP"

if [ $? -eq 0 ]; then
    echo "✓ Current database backed up to: $CURRENT_BACKUP"
else
    echo "❌ Failed to backup current database"
    exit 1
fi

echo ""
echo "⏳ Restoring database (this may take a few minutes)..."

# Restore database
gunzip < "$BACKUP_FILE" | mysql -u"$DB_USER" -p"$DB_PASSWORD" "$DB_NAME" 2>/dev/null

if [ $? -eq 0 ]; then
    echo ""
    echo "╔════════════════════════════════════════════════════════════╗"
    echo "║              ✓ Restore Successful!                        ║"
    echo "╚════════════════════════════════════════════════════════════╝"
    echo ""
    echo "✓ Database restored: $DB_NAME"
    echo "✓ Backup of previous database: $CURRENT_BACKUP"
    echo ""
else
    echo "❌ Restore failed!"
    echo "Attempting to restore from pre-restore backup..."
    
    gunzip < "$CURRENT_BACKUP" | mysql -u"$DB_USER" -p"$DB_PASSWORD" "$DB_NAME"
    
    if [ $? -eq 0 ]; then
        echo "✓ Restored from pre-restore backup"
    else
        echo "❌ Failed to restore even from backup!"
        echo "Database may be in an unstable state. Manual intervention needed."
        exit 1
    fi
    
    exit 1
fi

# Verify restore
echo "🧪 Verifying restore..."
TABLE_COUNT=$(mysql -u"$DB_USER" -p"$DB_PASSWORD" -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DB_NAME'")

if [ "$TABLE_COUNT" -gt 0 ]; then
    echo "✓ Database verification successful"
    echo "  Tables found: $TABLE_COUNT"
else
    echo "❌ Database verification failed - no tables found"
    exit 1
fi

echo ""
echo "✓ Restore completed successfully!"
echo ""
