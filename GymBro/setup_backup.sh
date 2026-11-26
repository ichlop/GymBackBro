#!/bin/bash

###############################################################################
# GymBro Backup Setup Script
# Configures automatic nightly backups with SSH key authentication
###############################################################################

echo "╔════════════════════════════════════════════════════════════╗"
echo "║     GymBro Automated Backup Setup                         ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""

# Check if running as root
if [ "$EUID" -ne 0 ]; then 
    echo "❌ This script must be run as root (use: sudo ./setup_backup.sh)"
    exit 1
fi

###############################################################################
# Step 1: Collect Configuration
###############################################################################

echo "📋 Configuration Setup"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# MySQL credentials
read -p "MySQL Username [root]: " DB_USER
DB_USER=${DB_USER:-root}

read -sp "MySQL Password: " DB_PASSWORD
echo ""

read -p "Database Name [mygym]: " DB_NAME
DB_NAME=${DB_NAME:-mygym}

# Admin laptop details
echo ""
read -p "Admin Username (laptop): " ADMIN_USER
read -p "Admin Host/IP (laptop): " ADMIN_HOST
read -p "Backup path on laptop [/home/admin/GymBro_Backups]: " ADMIN_BACKUP_PATH
ADMIN_BACKUP_PATH=${ADMIN_BACKUP_PATH:-/home/$ADMIN_USER/GymBro_Backups}

# Backup directory
read -p "Local backup directory [/home/gymbro/backups]: " BACKUP_DIR
BACKUP_DIR=${BACKUP_DIR:-/home/gymbro/backups}

# Backup time
read -p "Backup time (24h format, e.g., 02 for 2 AM) [02]: " BACKUP_HOUR
BACKUP_HOUR=${BACKUP_HOUR:-02}

echo ""
echo "📝 Configuration Summary:"
echo "  MySQL User: $DB_USER"
echo "  Database: $DB_NAME"
echo "  Admin: $ADMIN_USER@$ADMIN_HOST"
echo "  Remote path: $ADMIN_BACKUP_PATH"
echo "  Local backup dir: $BACKUP_DIR"
echo "  Backup time: $BACKUP_HOUR:00 (every night)"
echo ""

read -p "Continue? (y/n): " -n 1 -r
echo ""
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "Setup cancelled."
    exit 1
fi

###############################################################################
# Step 2: Create backup directory
###############################################################################

echo ""
echo "📁 Creating backup directory..."

mkdir -p "$BACKUP_DIR"
if [ $? -eq 0 ]; then
    echo "✓ Backup directory created: $BACKUP_DIR"
else
    echo "❌ Failed to create backup directory"
    exit 1
fi

###############################################################################
# Step 3: Setup SSH keys (passwordless login)
###############################################################################

echo ""
echo "🔐 SSH Key Setup"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

SSH_KEY_FILE="/root/.ssh/id_rsa_gymbro"

if [ -f "$SSH_KEY_FILE" ]; then
    echo "ℹ️  SSH key already exists: $SSH_KEY_FILE"
    read -p "Recreate? (y/n): " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        rm "$SSH_KEY_FILE" "$SSH_KEY_FILE.pub"
    fi
fi

if [ ! -f "$SSH_KEY_FILE" ]; then
    echo "Generating SSH key..."
    mkdir -p /root/.ssh
    ssh-keygen -t rsa -b 4096 -f "$SSH_KEY_FILE" -N "" -C "gymbro-backup@$(hostname)"
    
    if [ $? -eq 0 ]; then
        echo "✓ SSH key generated: $SSH_KEY_FILE"
        chmod 600 "$SSH_KEY_FILE"
        chmod 700 /root/.ssh
    else
        echo "❌ Failed to generate SSH key"
        exit 1
    fi
fi

echo ""
echo "📤 Next steps to setup passwordless SSH:"
echo ""
echo "1. Display the public key:"
echo "   cat $SSH_KEY_FILE.pub"
echo ""
echo "2. On admin's laptop, add to ~/.ssh/authorized_keys:"
echo "   mkdir -p ~/.ssh"
echo "   cat >> ~/.ssh/authorized_keys << 'EOF'"
echo "   $(cat $SSH_KEY_FILE.pub)"
echo "   EOF"
echo "   chmod 600 ~/.ssh/authorized_keys"
echo ""
echo "3. Test connection:"
echo "   ssh -i $SSH_KEY_FILE $ADMIN_USER@$ADMIN_HOST 'ls'"
echo ""
echo "4. If 'Permission denied', check:"
echo "   - SSH is enabled on laptop"
echo "   - SSH key added to authorized_keys"
echo "   - Laptop IP/hostname is correct"
echo ""

read -p "Press Enter when you've configured SSH on the laptop..."

# Test SSH connection
echo ""
echo "🧪 Testing SSH connection..."
ssh -i "$SSH_KEY_FILE" -o ConnectTimeout=5 "$ADMIN_USER@$ADMIN_HOST" "mkdir -p $ADMIN_BACKUP_PATH" 2>/dev/null

if [ $? -eq 0 ]; then
    echo "✓ SSH connection successful!"
else
    echo "❌ SSH connection failed. Please configure manually and run setup again."
    exit 1
fi

###############################################################################
# Step 4: Update backup script with configuration
###############################################################################

echo ""
echo "⚙️  Configuring backup script..."

BACKUP_SCRIPT="/usr/local/bin/backup_gymbro.sh"

# Copy and configure the backup script
cat > "$BACKUP_SCRIPT" << 'SCRIPT_EOF'
#!/bin/bash
DB_USER="DB_USER_PLACEHOLDER"
DB_PASSWORD="DB_PASSWORD_PLACEHOLDER"
DB_NAME="DB_NAME_PLACEHOLDER"
BACKUP_DIR="BACKUP_DIR_PLACEHOLDER"
ADMIN_USER="ADMIN_USER_PLACEHOLDER"
ADMIN_HOST="ADMIN_HOST_PLACEHOLDER"
ADMIN_BACKUP_PATH="ADMIN_BACKUP_PATH_PLACEHOLDER"
SSH_KEY="/root/.ssh/id_rsa_gymbro"
BACKUP_RETENTION_DAYS=30
LOG_FILE="/var/log/gymbro_backup.log"
TIMESTAMP=$(date '+%Y-%m-%d %H:%M:%S')

log() {
    echo "[$TIMESTAMP] $1" | tee -a "$LOG_FILE"
}

success() {
    echo "[$TIMESTAMP] ✓ $1" | tee -a "$LOG_FILE"
}

error() {
    echo "[$TIMESTAMP] ❌ ERROR: $1" | tee -a "$LOG_FILE"
}

[ ! -d "$BACKUP_DIR" ] && mkdir -p "$BACKUP_DIR"

BACKUP_FILE="$BACKUP_DIR/gymbro_${DB_NAME}_$(date +%Y%m%d_%H%M%S).sql.gz"

log "🔄 Starting backup..."

mysqldump -u"$DB_USER" -p"$DB_PASSWORD" \
    --single-transaction \
    --quick \
    --lock-tables=false \
    "$DB_NAME" | gzip > "$BACKUP_FILE"

if [ $? -eq 0 ]; then
    BACKUP_SIZE=$(du -h "$BACKUP_FILE" | cut -f1)
    success "Database backup created ($BACKUP_SIZE)"
    
    log "📤 Transferring to admin's laptop..."
    scp -i "$SSH_KEY" "$BACKUP_FILE" "$ADMIN_USER@$ADMIN_HOST:$ADMIN_BACKUP_PATH/" 2>/dev/null
    
    if [ $? -eq 0 ]; then
        success "Backup transferred successfully!"
    else
        error "Failed to transfer backup"
        exit 1
    fi
else
    error "Database backup failed"
    exit 1
fi

find "$BACKUP_DIR" -name "gymbro_*.sql.gz" -mtime +$BACKUP_RETENTION_DAYS -delete
success "Old backups cleaned up"

log "✓ Backup complete"
SCRIPT_EOF

# Replace placeholders
sed -i "s|DB_USER_PLACEHOLDER|$DB_USER|g" "$BACKUP_SCRIPT"
sed -i "s|DB_PASSWORD_PLACEHOLDER|$DB_PASSWORD|g" "$BACKUP_SCRIPT"
sed -i "s|DB_NAME_PLACEHOLDER|$DB_NAME|g" "$BACKUP_SCRIPT"
sed -i "s|BACKUP_DIR_PLACEHOLDER|$BACKUP_DIR|g" "$BACKUP_SCRIPT"
sed -i "s|ADMIN_USER_PLACEHOLDER|$ADMIN_USER|g" "$BACKUP_SCRIPT"
sed -i "s|ADMIN_HOST_PLACEHOLDER|$ADMIN_HOST|g" "$BACKUP_SCRIPT"
sed -i "s|ADMIN_BACKUP_PATH_PLACEHOLDER|$ADMIN_BACKUP_PATH|g" "$BACKUP_SCRIPT"

chmod +x "$BACKUP_SCRIPT"
echo "✓ Backup script configured: $BACKUP_SCRIPT"

###############################################################################
# Step 5: Setup cron job
###############################################################################

echo ""
echo "⏰ Setting up cron job..."

CRON_JOB="0 $BACKUP_HOUR * * * $BACKUP_SCRIPT >> /var/log/gymbro_backup.log 2>&1"

# Remove existing cron job if present
crontab -l 2>/dev/null | grep -v "$BACKUP_SCRIPT" | crontab - 2>/dev/null

# Add new cron job
echo "$CRON_JOB" | crontab -

if [ $? -eq 0 ]; then
    echo "✓ Cron job scheduled for $BACKUP_HOUR:00 every night"
    crontab -l | grep "$BACKUP_SCRIPT"
else
    echo "❌ Failed to setup cron job"
    exit 1
fi

###############################################################################
# Step 6: Test backup
###############################################################################

echo ""
echo "🧪 Running test backup..."

$BACKUP_SCRIPT

if [ $? -eq 0 ]; then
    echo "✓ Test backup successful!"
else
    echo "⚠️  Test backup failed. Please check logs: /var/log/gymbro_backup.log"
fi

###############################################################################
# Summary
###############################################################################

echo ""
echo "╔════════════════════════════════════════════════════════════╗"
echo "║            ✓ Setup Complete!                              ║"
echo "╚════════════════════════════════════════════════════════════╝"
echo ""
echo "📋 Backup Configuration:"
echo "  Schedule: Every night at $BACKUP_HOUR:00"
echo "  Database: $DB_NAME"
echo "  Local storage: $BACKUP_DIR"
echo "  Admin backup: $ADMIN_USER@$ADMIN_HOST:$ADMIN_BACKUP_PATH"
echo ""
echo "📝 Useful Commands:"
echo "  View logs:      tail -f /var/log/gymbro_backup.log"
echo "  Manual backup:  $BACKUP_SCRIPT"
echo "  View cron jobs: crontab -l"
echo "  Edit cron:      crontab -e"
echo ""
echo "📚 Restore Database:"
echo "  gunzip < backup_file.sql.gz | mysql -u$DB_USER -p $DB_NAME"
echo ""
