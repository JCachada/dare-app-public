# Dare App Deployment Guide

This guide covers two deployment scenarios for the Dare App: hobby deployment for personal use and production deployment for app store distribution.

## Table of Contents

- [Overview](#overview)
- [Perspective 1: Hobby Deployment (Cheapest Way)](#perspective-1-hobby-deployment-cheapest-way)
- [Perspective 2: Production Deployment (App Store Ready)](#perspective-2-production-deployment-app-store-ready)
- [Troubleshooting](#troubleshooting)

## Overview

The Dare App consists of:

- **Mobile App**: Android app built with Kotlin and Jetpack Compose
- **Backend API**: Node.js server with Express and SQLite database

## Perspective 1: Hobby Deployment (Cheapest & Simplest Way)

### The Super Simple Approach: Use Railway

**Why Railway?** It's the easiest way to deploy with just a few clicks and costs only $5/month.

### Step 1: Deploy Backend (5 minutes)

1. **Go to [Railway.app](https://railway.app)** and sign up with GitHub
2. **Click "Deploy from GitHub repo"**
3. **Connect your GitHub account** and select this repository
4. **Add PostgreSQL database:**
   - In Railway dashboard, click "Add Plugin"
   - Select "PostgreSQL"
   - Railway will create a database and set environment variables automatically
5. **Railway will automatically:**
   - Detect it's a Node.js app
   - Connect to the PostgreSQL database
   - Install dependencies
   - Run database migrations on startup
   - Start your backend
   - Give you a URL like `https://your-app.up.railway.app`

That's it! Your backend is running with a database and all tables created.

### Step 2: Configure the Mobile App (2 minutes)

1. **Copy your Railway URL** from the Railway dashboard

2. **Set environment variables** for the mobile build:

   **Option A - For GitHub Actions/CI:**
   Set this repository secret in your GitHub repository settings:
   ```
   BACKEND_BASE_URL=https://your-app.up.railway.app
   ```

   **Option B - For local development:**
   Create a `.env` file in the `mobile/` directory:
   ```bash
   cd mobile
   cp .env .env  # Edit the .env file with your URL
   ```
   
   Then edit `mobile/.env`:
   ```properties
   BACKEND_BASE_URL=https://your-app.up.railway.app
   ```

3. **Build the APK:**
   ```bash
   cd mobile
   # If using local .env file:
   source .env && ./gradlew assembleDebug
   
   # If environment variables already set:
   ./gradlew assembleDebug
   ```

   **Important:** The mobile app now uses environment variables instead of hardcoded URLs. This allows you to build different APKs for different environments without changing code.

### Step 3: Install on Your Phones (5 minutes)

1. **Find your APK file** at: `mobile/app/build/outputs/apk/debug/app-debug.apk`

2. **Send it to both phones** (email, Google Drive, whatever)

3. **On each phone:**
   - Go to Settings > Security > "Install unknown apps"
   - Allow your file manager to install apps
   - Open the APK file and install

### Step 4: Test It Works!

1. **Open the app on phone #1**
2. **Choose "I'm the Darer"** and enter your name
3. **Share the Session ID** with your friend
4. **On phone #2:** Choose "I'm the Dare Doer" and enter the session ID
5. **Start daring each other!**

### That's It!

**Total cost:** $5/month for Railway (includes PostgreSQL database)
**Total setup time:** ~15 minutes
**Technical knowledge needed:** Copy/paste a URL

### Alternative: Even Cheaper with Render (Free Tier)

If you want to try for free first:

1. **Go to [Render.com](https://render.com)** and create account
2. **Create PostgreSQL database:**
   - Click "New +" → "PostgreSQL"
   - Choose free tier
   - Note the database URL they provide
3. **Deploy your app:**
   - Click "New +" → "Web Service"
   - Connect GitHub repo
   - Set environment variables in Render dashboard:
     ```
     DATABASE_URL=postgresql://[the URL Render gave you]
     NODE_ENV=production
     PORT=10000
     ```
4. **Free tier limitations:**
   - App "sleeps" after 15 minutes of inactivity
   - Takes 30 seconds to "wake up" when you use it
   - Perfect for testing with a friend occasionally

**Cost:** FREE (but slower)

### If You Get Stuck

**"Can't find the Railway URL":**

- Look for "Domains" section in Railway dashboard
- Copy the `.up.railway.app` URL

**"APK won't install":**

- Make sure you enabled "Unknown sources"
- Try a different file transfer method

**"App says 'Cannot connect'":**

- Double-check you copied the Railway URL correctly
- Make sure it starts with `https://` (not `http://`)
- Test the URL in your phone's web browser first

**"Backend fails to start":**

- Make sure you added the PostgreSQL plugin in Railway
- Check Railway logs for database connection errors
- Verify environment variables are set correctly

---

## Perspective 2: Production Deployment (App Store Ready)

### Additional Requirements for Production

1. **SSL/HTTPS Certificate** (required for app stores)
2. **Professional app signing certificates**
3. **Google Play Developer Account** ($25 one-time)
4. **Scalable hosting solution**
5. **Monitoring and logging**
6. **Privacy policy and terms of service**

### Step 1: Production-Grade Backend Deployment

**Option A: Cloud Platform (Recommended)**

**Using DigitalOcean App Platform:**

1. Create a DigitalOcean account
2. Connect your GitHub repository
3. Create a new App with these settings:
   - Source: GitHub repository
   - Build command: `npm install`
   - Run command: `npm start`
   - Environment variables:
     ```
     NODE_ENV=production
     PORT=8080
     DATABASE_URL=/app/database.sqlite
     ```

**Using Railway/Render:**

1. Connect your GitHub repository
2. Railway will auto-detect Node.js
3. Set environment variables in the dashboard
4. Deploy automatically on git push

**Option B: VPS with Production Setup**

1. **Use a more powerful VPS:**

   - 2GB+ RAM, 2+ CPU cores
   - SSD storage
   - 99.9% uptime guarantee

2. **Set up SSL certificate:**

   ```bash
   # Install Certbot
   sudo apt-get install certbot python3-certbot-nginx

   # Get SSL certificate
   sudo certbot --nginx -d yourdomain.com
   ```

3. **Configure production Nginx:**

   ```nginx
   server {
       listen 443 ssl http2;
       server_name yourdomain.com;

       ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
       ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

       location / {
           proxy_pass http://localhost:3000;
           proxy_http_version 1.1;
           proxy_set_header Upgrade $http_upgrade;
           proxy_set_header Connection 'upgrade';
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
           proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
           proxy_set_header X-Forwarded-Proto $scheme;
           proxy_cache_bypass $http_upgrade;
       }
   }

   # Redirect HTTP to HTTPS
   server {
       listen 80;
       server_name yourdomain.com;
       return 301 https://$server_name$request_uri;
   }
   ```

### Step 2: Production Mobile App Configuration

1. **Update config for HTTPS:**

   Set the backend URL (choose one):

   ```bash
   # Environment variable:
   export BACKEND_BASE_URL=https://yourdomain.com
   
   # Or .env file in project root:
   echo "BACKEND_BASE_URL=https://yourdomain.com" > .env
   ```

2. **Remove cleartext traffic allowance:**

   Remove `android:usesCleartextTraffic="true"` from AndroidManifest.xml

3. **Configure app signing:**

   Create `mobile/app/keystore.properties`:

   ```properties
   storePassword=your_keystore_password
   keyPassword=your_key_password
   keyAlias=your_key_alias
   storeFile=path_to_your_keystore_file
   ```

4. **Generate a release keystore:**

   ```bash
   keytool -genkey -v -keystore dare-app-release.keystore -alias dare-app -keyalg RSA -keysize 2048 -validity 10000
   ```

5. **Update build.gradle for signing:**

   Add to `mobile/app/build.gradle`:

   ```kotlin
   android {
       signingConfigs {
           release {
               if (project.hasProperty('MYAPP_RELEASE_STORE_FILE')) {
                   storeFile file(MYAPP_RELEASE_STORE_FILE)
                   storePassword MYAPP_RELEASE_STORE_PASSWORD
                   keyAlias MYAPP_RELEASE_KEY_ALIAS
                   keyPassword MYAPP_RELEASE_KEY_PASSWORD
               }
           }
       }
       buildTypes {
           release {
               signingConfig signingConfigs.release
               minifyEnabled true
               proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
           }
       }
   }
   ```

### Step 3: Build Production APK/AAB

1. **Build signed release APK:**

   ```bash
   cd mobile
   ./gradlew assembleRelease
   ```

2. **Build Android App Bundle (AAB) for Play Store:**
   ```bash
   ./gradlew bundleRelease
   ```

### Step 4: App Store Preparation

1. **Create Google Play Developer Account:**

   - Pay $25 registration fee
   - Complete developer profile

2. **Prepare app store assets:**

   - App icon (512x512 PNG)
   - Screenshots (phone and tablet)
   - Feature graphic (1024x500)
   - App description
   - Privacy policy URL
   - Terms of service URL

3. **Create privacy policy:**

   Host a privacy policy on your website covering:

   - Data collection (session IDs, device IDs, names)
   - Data usage (gameplay, synchronization)
   - Data sharing (none)
   - Data retention
   - User rights

4. **Upload to Google Play Console:**
   - Upload AAB file
   - Fill in store listing details
   - Set content ratings
   - Configure pricing and distribution
   - Submit for review

### Step 5: Production Monitoring and Maintenance

1. **Set up monitoring:**

   ```bash
   # Install and configure monitoring tools
   npm install -g pm2
   pm2 install pm2-logrotate

   # Set up server monitoring
   pm2 monitor
   ```

2. **Configure logging:**

   Add to your backend package.json:

   ```json
   {
     "dependencies": {
       "winston": "^3.8.2",
       "winston-daily-rotate-file": "^4.7.1"
     }
   }
   ```

3. **Set up automated backups:**

   ```bash
   # Create backup script
   #!/bin/bash
   # backup-database.sh
   cp database.sqlite "backup/database-$(date +%Y%m%d).sqlite"
   find backup/ -name "*.sqlite" -mtime +7 -delete

   # Add to crontab
   crontab -e
   # Add: 0 2 * * * /path/to/backup-database.sh
   ```

### Step 6: Production Cost Summary

**Estimated monthly costs:**

- Cloud hosting (DigitalOcean/Railway): $10-25/month
- Domain name: $10-15/year
- SSL certificate: Free (Let's Encrypt)
- Google Play Developer: $25 one-time
- Monitoring/logs: $0-10/month
- **Total: ~$15-35/month + $25 one-time**

### Key Differences from Hobby Deployment

1. **HTTPS is mandatory** for app store deployment
2. **Signed release builds** required instead of debug APKs
3. **Scalable hosting** to handle multiple users
4. **Legal requirements** (privacy policy, terms of service)
5. **Professional monitoring** and error tracking
6. **Automated backups** and disaster recovery
7. **App store compliance** and review process

---

## Troubleshooting

### Common Backend Issues

**"Cannot connect to backend":**

- Check if backend is running: `pm2 status`
- Verify port is open: `netstat -tlnp | grep 3000`
- Check firewall settings: `sudo ufw status`

**"Database errors":**

- Ensure write permissions: `chmod 664 database.sqlite`
- Check disk space: `df -h`

### Common Mobile App Issues

**"Network Security Policy" errors:**

- For hobby: Ensure `usesCleartextTraffic="true"` is set
- For production: Use HTTPS URLs only

**"App won't install":**

- Enable "Unknown sources" for hobby deployment
- For production: Use signed APK/AAB

**"Cannot find backend":**

- Double-check your BACKEND_BASE_URL environment variable
- Test backend URL in browser first
- Ensure no typos in protocol (http vs https)

### Network Testing Commands

```bash
# Test backend accessibility
curl -v http://your-server:3000/health

# Check if port is listening
telnet your-server 3000
```

This deployment guide should get you running in both scenarios! The hobby deployment can be done in an afternoon, while production deployment requires more planning and preparation for app store submission.
