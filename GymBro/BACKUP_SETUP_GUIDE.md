# GymBro Backup Setup Guide

## Overview

This guide sets up **automatic nightly database backups** that are:
- Encrypted via SSH
- Compressed (gzip)
- Transferred to admin's laptop automatically
- Kept for 30 days locally
- Easy to restore

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│              GymBro Server (at gym)                          │
│              ┌──────────────────────┐                        │
│              │ MySQL Database       │                        │
│              │ (mygym)              │                        │
│              └──────────┬───────────┘                        │
│                         │                                    │
│              ┌──────────▼───────────┐                        │
│              │ Backup Script        │ (runs 2 AM)           │
│              │ backup_gymbro.sh     │                        │
│              └──────────┬───────────┘                        │
│                         │ (SSH)                              │
│                         │ (Encrypted)                        │
└──────────────┼──────────────────────────────────────────────┘
               │
               │ ┌─────────────────────────────────────────────
               │ │
               ▼ ▼
        ┌──────────────────────┐
        │ Admin's Laptop       │
        │ /home/admin/         │
        │ GymBro_Backups/      │
        │                      │
        │ Daily backup files:  │
        │ gymbro_mygym_       │
        │   20240115_020000... │
        └──────────────────────┘
```

## Setup Steps

### Step 1: Copy files to server

On your server (Ubuntu Linux):

```bash
# Copy scripts to server
cd /path/to/GymBro

# Make scripts executable
chmod +x backup_database.sh setup_backup.sh restore_database.sh

# Copy to system location
sudo cp setup_backup.sh /usr/local/bin/
sudo cp restore_database.sh /usr/local/bin/
```

### Step 2: Run Setup Script

```bash
# Run as root
sudo /usr/local/bin/setup_backup.sh
```

The script will ask for:
1. **MySQL Username** (default: root)
2. **MySQL Password** (your database password)
3. **Database Name** (default: mygym)
4. **Admin Username** (your laptop username)
5. **Admin Host** (laptop IP or hostname, e.g., 192.168.1.100)
6. **Backup path** (where to store on laptop, default: ~/GymBro_Backups)
7. **Backup time** (time of day, default: 02:00 AM)

### Step 3: SSH Key Configuration

The setup script generates SSH keys. You need to add the public key to your laptop:

**On your LAPTOP:**

```bash
# Create .ssh directory if not exists
mkdir -p ~/.ssh
chmod 700 ~/.ssh

# Get the public key from server and add it
# (The setup script will display: cat /root/.ssh/id_rsa_gymbro.pub)

# For example, if admin user is "john":
cat >> ~/.ssh/authorized_keys << 'EOF'
ssh-rsa AAAAB3NzaC1yc2E... (paste the key here)
EOF

chmod 600 ~/.ssh/authorized_keys
```

### Step 4: Verify Setup

Test the backup manually:

```bash
# On server
sudo /usr/local/bin/backup_gymbro.sh

# Check logs
sudo tail -f /var/log/gymbro_backup.log
```

You should see:
```
🔄 Starting backup...
✓ Database backup created (45MB)
📤 Transferring to admin's laptop...
✓ Backup transferred successfully!
✓ Backup complete
```

---

## Automatic Nightly Backups

After setup, backups run automatically every night at **2:00 AM** (or your chosen time).

**View scheduled backups:**
```bash
crontab -l
```

**View backup history:**
```bash
sudo tail -f /var/log/gymbro_backup.log
```

---

## How to Restore

### Option 1: Restore from local backup (on server)

```bash
sudo /usr/local/bin/restore_database.sh /home/gymbro/backups/gymbro_mygym_20240115_020000.sql.gz
```

### Option 2: Restore from admin's laptop backup

First copy the backup file back to server, then:

```bash
# Copy from laptop to server via SCP
scp ~/GymBro_Backups/gymbro_mygym_20240115_020000.sql.gz root@server:/tmp/

# Then restore
sudo /usr/local/bin/restore_database.sh /tmp/gymbro_mygym_20240115_020000.sql.gz
```

### What the restore does:
1. ✓ Backs up current database (safety copy)
2. ✓ Restores from your chosen backup
3. ✓ Verifies restoration
4. ✓ Keeps the pre-restore backup for safety

---

## Troubleshooting

### Backup fails with "Connection refused"

**Check if MySQL is running:**
```bash
sudo systemctl status mysql

# If not running:
sudo systemctl start mysql
```

### SSH connection fails

**Test SSH manually:**
```bash
ssh -i /root/.ssh/id_rsa_gymbro admin@laptop "ls"
```

**If fails:**
- Check laptop IP/hostname is correct
- Verify SSH is enabled on laptop
- Verify public key is in `~/.ssh/authorized_keys`
- Check laptop firewall allows SSH (port 22)

### Can't find backup directory

```bash
# List backups on server
ls -lh /home/gymbro/backups/

# List backups on laptop
ls -lh ~/GymBro_Backups/
```

### Disk space issues

```bash
# Check disk space
df -h

# Manual cleanup of old backups
sudo find /home/gymbro/backups -name "*.sql.gz" -mtime +30 -delete
```

---

## Best Practices

1. **Test restore regularly** (monthly)
   - Verify backups are actually restorable
   - Check data integrity

2. **Keep multiple backups**
   - Local: Last 30 days on server
   - Remote: Admin's laptop
   - Optional: Weekly archive to external drive

3. **Monitor backup logs**
   - Check `/var/log/gymbro_backup.log` weekly
   - Set up email alerts for failures

4. **Secure your SSH keys**
   - Don't share `/root/.ssh/id_rsa_gymbro`
   - Restrict file permissions
   - Rotate keys periodically

5. **Test admin laptop access**
   - Ensure admin can always SSH to server
   - Test restore process quarterly

---

## File Locations

| Item | Location |
|------|----------|
| Backup script | `/usr/local/bin/backup_gymbro.sh` |
| Restore script | `/usr/local/bin/restore_database.sh` |
| Local backups | `/home/gymbro/backups/` |
| Logs | `/var/log/gymbro_backup.log` |
| SSH keys | `/root/.ssh/id_rsa_gymbro*` |
| Cron schedule | `crontab -l` |

---

## Quick Reference Commands

```bash
# Run backup manually
sudo /usr/local/bin/backup_gymbro.sh

# Restore database
sudo /usr/local/bin/restore_database.sh /path/to/backup.sql.gz

# View logs
sudo tail -100 /var/log/gymbro_backup.log

# List local backups
ls -lh /home/gymbro/backups/

# List admin's backups (from admin's laptop)
ls -lh ~/GymBro_Backups/

# Edit backup schedule
sudo crontab -e

# View cron jobs
crontab -l

# Test SSH connection
ssh -i /root/.ssh/id_rsa_gymbro admin@laptop "echo Connected!"

# Manual cleanup (delete backups older than 30 days)
sudo find /home/gymbro/backups -name "*.sql.gz" -mtime +30 -delete
```

---

## Example Backup Schedule

```
Time:        What happens
─────────────────────────────────────────
01:55 AM     MySQL dump starts
02:00 AM     Backup compressed
02:05 AM     SSH transfer starts
02:10 AM     Transfer completes
02:15 AM     Logs updated
02:20 AM     Process complete
```

Average time: **20 minutes** (depends on database size)

---

## Support

For issues:
1. Check logs: `sudo tail -f /var/log/gymbro_backup.log`
2. Run manual test: `sudo /usr/local/bin/backup_gymbro.sh`
3. Verify SSH: `ssh -i /root/.ssh/id_rsa_gymbro admin@laptop "ls"`
4. Check MySQL: `sudo systemctl status mysql`
5. Check disk space: `df -h`

---

**Backup is critical! Test restoration at least monthly.** 🔒
