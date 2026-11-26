#!/bin/bash

###############################################################################
# GymBro Database Backup Script
# Backs up MySQL database every night and sends to admin's laptop
# 
# Setup:
#   1. Run: chmod +x backup_database.sh
#   2. Add to crontab: 0 2 * * * /path/to/backup_database.sh
#      (Runs at 2 AM every night)
###############################################################################

# Configuration
DB_USER="root"
DB_PASSWORD="your_mysql_password"  # CHANGE THIS!
DB_NAME="mygym"
BACKUP_DIR="/home/gymbro/backups"
BACKUP_RETENTION_DAYS=30

# Admin laptop details
ADMIN_USER="admin"                          # CHANGE THIS - your laptop username
ADMIN_HOST="192.168.1.100"                  # CHANGE THIS - your laptop IP or hostname
ADMIN_BACKUP_PATH="/home/admin/GymBro_Backups"  # CHANGE THIS - where to store backups

# Logging
LOG_FILE="/var/log/gymbro_backup.log"
TIMESTAMP=$(date '+%Y-%m-%d %H:%M:%S')

###############################################################################
# Helper Functions
###############################################################################

log() {
    echo "[$TIMESTAMP] $1" | tee -a "$LOG_FILE"
}

error() {
    echo "[$TIMESTAMP] ❌ ERROR: $1" | tee -a "$LOG_FILE"
    # Optional: Send email notification
    # echo "GymBro Backup Error: $1" | mail -s "GymBro Backup Failed" admin@gymbro.com
}

success() {
    echo "[$TIMESTAMP] ✓ $1" | tee -a "$LOG_FILE"
}

###############################################################################
# Create backup directory if not exists
###############################################################################

if [ ! -d "$BACKUP_DIR" ]; then
    log "Creating backup directory: $BACKUP_DIR"
    mkdir -p "$BACKUP_DIR"
    if [ $? -ne 0 ]; then
        error "Failed to create backup directory"
        exit 1
    fi
fi

###############################################################################
# Create database backup
###############################################################################

BACKUP_FILE="$BACKUP_DIR/gymbro_${DB_NAME}_$(date +%Y%m%d_%H%M%S).sql.gz"

log "Starting database backup..."
log "Database: $DB_NAME"
log "Backup file: $BACKUP_FILE"

# Create MySQL dump and compress it
mysqldump -u"$DB_USER" -p"$DB_PASSWORD" \
    --single-transaction \
    --quick \
    --lock-tables=false \
    "$DB_NAME" | gzip > "$BACKUP_FILE"

if [ $? -eq 0 ]; then
    BACKUP_SIZE=$(du -h "$BACKUP_FILE" | cut -f1)
    success "Database backup created successfully (Size: $BACKUP_SIZE)"
else
    error "Failed to create database backup"
    exit 1
fi

###############################################################################
# Create application files backup (optional but recommended)
###############################################################################

APP_BACKUP_FILE="$BACKUP_DIR/gymbro_app_$(date +%Y%m%d_%H%M%S).tar.gz"

log "Backing up application files..."

tar --exclude='.git' \
    --exclude='target' \
    --exclude='node_modules' \
    --exclude='.m2' \
    -czf "$APP_BACKUP_FILE" \
    /path/to/gymbro/application 2>/dev/null

if [ $? -eq 0 ]; then
    APP_BACKUP_SIZE=$(du -h "$APP_BACKUP_FILE" | cut -f1)
    success "Application backup created successfully (Size: $APP_BACKUP_SIZE)"
else
    log "⚠️  Warning: Application backup failed (continuing anyway)"
fi

###############################################################################
# Send backup to admin's laptop via SCP
###############################################################################

log "Sending backup to admin's laptop..."
log "Admin host: $ADMIN_USER@$ADMIN_HOST"
log "Target path: $ADMIN_BACKUP_PATH"

# Create remote directory if not exists
ssh "$ADMIN_USER@$ADMIN_HOST" "mkdir -p $ADMIN_BACKUP_PATH" 2>/dev/null

if [ $? -ne 0 ]; then
    error "Failed to connect to admin's laptop or create directory"
    error "Make sure:"
    error "  1. SSH key is configured (ssh-keygen && ssh-copy-id)"
    error "  2. Admin host IP/hostname is correct: $ADMIN_HOST"
    error "  3. Admin user is correct: $ADMIN_USER"
    error "  4. Directory exists or can be created: $ADMIN_BACKUP_PATH"
    exit 1
fi

# Send database backup
log "Transferring database backup..."
scp "$BACKUP_FILE" "$ADMIN_USER@$ADMIN_HOST:$ADMIN_BACKUP_PATH/" 2>/dev/null

if [ $? -eq 0 ]; then
    success "Database backup transferred successfully"
else
    error "Failed to transfer database backup"
    exit 1
fi

# Send application backup if it exists
if [ -f "$APP_BACKUP_FILE" ]; then
    log "Transferring application backup..."
    scp "$APP_BACKUP_FILE" "$ADMIN_USER@$ADMIN_HOST:$ADMIN_BACKUP_PATH/" 2>/dev/null
    
    if [ $? -eq 0 ]; then
        success "Application backup transferred successfully"
    else
        log "⚠️  Warning: Failed to transfer application backup"
    fi
fi

###############################################################################
# Create metadata file
###############################################################################

METADATA_FILE="$ADMIN_BACKUP_PATH/BACKUP_INFO_$(date +%Y%m%d_%H%M%S).txt"

ssh "$ADMIN_USER@$ADMIN_HOST" "cat > $METADATA_FILE" << EOF
╔═══════════════════════════════════════════════════════════════╗
║            GymBro Database Backup Information                 ║
╚═══════════════════════════════════════════════════════════════╝

Backup Date:        $(date '+%Y-%m-%d %H:%M:%S')
Database Name:      $DB_NAME
Database Backup:    $(basename $BACKUP_FILE)
Database Size:      $BACKUP_SIZE

Application Backup: $([ -f "$APP_BACKUP_FILE" ] && basename $APP_BACKUP_FILE || "N/A")
Application Size:   $([ -f "$APP_BACKUP_FILE" ] && du -h "$APP_BACKUP_FILE" | cut -f1 || "N/A")

Server:             $(hostname)
Backup Server Path: $BACKUP_DIR

═══════════════════════════════════════════════════════════════

To restore database:
  gunzip < database_backup.sql.gz | mysql -u$DB_USER -p $DB_NAME

To restore application:
  tar -xzf app_backup.tar.gz -C /path/to/restore/

═══════════════════════════════════════════════════════════════
EOF

success "Metadata file created"

###############################################################################
# Clean up old backups on server (keep only last 30 days)
###############################################################################

log "Cleaning up old backups (keeping last $BACKUP_RETENTION_DAYS days)..."

find "$BACKUP_DIR" -name "gymbro_*.sql.gz" -mtime +$BACKUP_RETENTION_DAYS -delete

if [ $? -eq 0 ]; then
    success "Old backups cleaned up successfully"
else
    log "⚠️  Warning: Failed to clean up old backups"
fi

###############################################################################
# Final Summary
###############################################################################

BACKUP_COUNT=$(ls -1 "$BACKUP_DIR" | wc -l)
TOTAL_SIZE=$(du -sh "$BACKUP_DIR" | cut -f1)

log "═══════════════════════════════════════════════════════════════"
log "BACKUP SUMMARY"
log "═══════════════════════════════════════════════════════════════"
success "✓ Backup completed successfully!"
log "Total backups in local directory: $BACKUP_COUNT"
log "Total local backup size: $TOTAL_SIZE"
log "All backups transferred to: $ADMIN_USER@$ADMIN_HOST:$ADMIN_BACKUP_PATH"
log "═══════════════════════════════════════════════════════════════"

exit 0
