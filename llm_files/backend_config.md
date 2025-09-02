# Backend Configuration Guide

This project is set up to easily connect to different database backends without code changes.

## Backend Database Configuration

### File: `backend/api/.env`

Edit this file to point to your hobby database:

```env
# For your hobby database:
DB_HOST=your-hobby-db-host.com
DB_PORT=5432
DB_USERNAME=your-db-username
DB_PASSWORD=your-db-password
DB_NAME=your-db-name
NODE_ENV=production
```

### Starting the Backend

```bash
cd backend/api
npm install
npm run start:dev
```

The backend will be available at `http://localhost:3000`

## Mobile App Configuration

### Environment Variable Setup

The mobile app uses environment variables for secure configuration without hardcoded URLs.

#### Local Development

Create a `.env` file in the `mobile/` directory:

```bash
cd mobile
cat > .env << EOF
# Backend URL for mobile app
BACKEND_BASE_URL=your-backend-url-here
EOF
```

**Examples:**
```properties
# For testing with emulator (connects to your local backend):
BACKEND_BASE_URL=http://10.0.2.2:3000

# For testing with physical device on same WiFi:
BACKEND_BASE_URL=http://192.168.1.100:3000

# For remote hobby database backend:
BACKEND_BASE_URL=https://your-backend-url.com
```

#### CI/CD Setup

For GitHub Actions, set `BACKEND_BASE_URL` as a repository variable:
1. Go to repo Settings → Secrets and variables → Actions
2. Under "Variables" tab, add `BACKEND_BASE_URL`

### Building the Mobile App

```bash
cd mobile
source .env && ./gradlew assembleDebug
```

The APK will be generated with your configuration baked in. The build will fail safely if `BACKEND_BASE_URL` is not set.

## Quick Setup for Testing

1. Set up your hobby database backend
2. Edit `backend/api/.env` with your database credentials
3. Start the backend: `cd backend/api && npm run start:dev`
4. Create `mobile/.env` with your backend URL: `BACKEND_BASE_URL=your-url`
5. Build mobile app: `cd mobile && source .env && ./gradlew assembleDebug`
6. Install the APK on your devices

## Network Configuration Notes

- **Emulator**: Use `10.0.2.2` to connect to host machine's localhost
- **Physical Device**: Use your computer's IP address (find with `ipconfig` or `ifconfig`)
- **Remote Backend**: Use the full HTTPS URL (e.g., `https://your-app.railway.app`)

Both devices need to be able to reach the backend URL you configure.
