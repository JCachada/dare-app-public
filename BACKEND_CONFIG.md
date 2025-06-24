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

### File: `mobile/mobile-config.properties`

Edit this file to point the mobile app to your backend:

```properties
# For testing with emulator (connects to your local backend):
backend.base.url=http://10.0.2.2:3000
backend.ws.url=ws://10.0.2.2:3000

# For testing with physical device on same WiFi:
backend.base.url=http://192.168.1.100:3000
backend.ws.url=ws://192.168.1.100:3000

# For remote hobby database backend:
backend.base.url=https://your-backend-url.com
backend.ws.url=wss://your-backend-url.com
```

### Building the Mobile App

```bash
cd mobile
./gradlew assembleDebug
```

The APK will be generated with your configuration baked in.

## Quick Setup for Testing

1. Set up your hobby database backend
2. Edit `backend/api/.env` with your database credentials
3. Start the backend: `cd backend/api && npm run start:dev`
4. Edit `mobile/mobile-config.properties` with your backend URL
5. Build mobile app: `cd mobile && ./gradlew assembleDebug`
6. Install the APK on your and your wife's devices

## Network Configuration Notes

- **Emulator**: Use `10.0.2.2` to connect to host machine's localhost
- **Physical Device**: Use your computer's IP address (find with `ipconfig` or `ifconfig`)
- **Remote Backend**: Use the full URL (http/https and ws/wss)

Both devices need to be able to reach the backend URL you configure.
