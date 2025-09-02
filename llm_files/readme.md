# Dare App

A real-time mobile app for friends to challenge each other with dares and earn prizes. One person becomes the "Darer" who creates challenges, while the other is the "Dare Doer" who completes them to earn points and redeem prizes.

## 🎯 What It Does

**For the Darer:**

- Create custom dares with point values and comments
- Approve or reject completed dares
- Propose prizes that can be redeemed with points
- Track your friend's progress and achievements

**For the Dare Doer:**

- View and accept available dares
- Complete challenges and submit for approval
- Earn points for approved dares
- Browse and redeem prizes with earned points

**Real-time Features:**

- Instant synchronization between devices via polling
- Live notifications for new dares, approvals, and prize proposals
- Seamless role-based UI that adapts to your position

## 🏗️ Architecture

### Mobile App (Android)

- **Language:** Kotlin with Jetpack Compose
- **Architecture:** MVVM with Repository pattern
- **Features:** Material Design 3, real-time polling sync, role-based navigation
- **Location:** `mobile/`

### Backend API

- **Language:** Node.js with Express
- **Database:** SQLite with migrations
- **Features:** RESTful API, session management, polling endpoints
- **Location:** `backend/`

### Key Components

- **Session Management:** Secure pairing between devices using session IDs
- **Points System:** Automatic point calculation and award tracking
- **Real-time Sync:** Polling-based live updates between paired devices
- **Notification System:** In-app notifications for all major events

## 🧪 Testing

Comprehensive test suite with **74 tests** across multiple layers:

### Test Coverage

- **Unit Tests (67):** Repository logic, data models, UI components
- **Integration Tests:** API endpoints, polling communication
- **E2E Tests:** Complete user flows, navigation, cross-device scenarios
- **Regression Tests:** Critical path validation, edge cases

### Test Categories

```
tests/
├── unit/           # Fast, isolated component tests
├── integration/    # API and service interaction tests
├── e2e/           # End-to-end user journey tests
└── regression/    # Critical functionality protection
```

### Running Tests

```bash
# Mobile unit tests
cd mobile && ./gradlew test

# Mobile E2E tests (requires Android emulator)
cd mobile && ./gradlew connectedAndroidTest

# Backend tests
cd backend && npm test
```

## 🚀 Quick Start

### Option 1: Hobby Deployment (15 minutes)

1. Deploy backend to [Railway.app](https://railway.app) (1-click deploy)
2. Set your Railway URL (choose one):
   - **Environment variable:** `export BACKEND_BASE_URL=https://your-railway-url.up.railway.app`
   - **Or .env file:** `echo "BACKEND_BASE_URL=https://your-railway-url.up.railway.app" > .env`
3. Build APK: `cd mobile && ./gradlew assembleDebug`
4. Install on both phones and start daring!

**Cost:** $5/month or FREE with Render.com

### Option 2: Local Development

```bash
# Set up local backend URL (choose one):
export BACKEND_BASE_URL=http://10.0.2.2:3000
# OR create .env file: echo "BACKEND_BASE_URL=http://10.0.2.2:3000" > .env

# Start backend
cd backend && npm install && npm start

# Build mobile app
cd mobile && ./gradlew assembleDebug
```

See [DEPLOYMENT.md](DEPLOYMENT.md) for detailed setup instructions.

## 📁 Project Structure

```
dare-app-claude/
├── backend/                 # Node.js API server
│   ├── src/
│   │   ├── entities/       # Database entities
│   │   ├── dares/          # Dare management
│   │   ├── prizes/         # Prize system
│   │   ├── sessions/       # Session management
│   │   ├── notifications/  # Notification system
│   │   └── points/         # Points & awards
│   ├── migrations/         # Database schema
│   └── tests/             # Backend test suite
├── mobile/                 # Android app
│   ├── app/src/main/kotlin/com/dareapp/
│   │   ├── data/          # Repositories, API clients
│   │   ├── ui/            # Compose screens & components
│   │   └── utils/         # Helper functions
│   └── tests/             # Mobile test suite
├── DEPLOYMENT.md          # Deployment guide (hobby + production)
├── CLAUDE.md             # Development guidelines
└── README.md             # This file
```

## 💡 How It Was Built

This project was developed through a structured 9-prompt approach using Claude Code:

1. **Initialize Monorepo & CI** - Project structure, Git workflows, pre-commit hooks
2. **Session & Device Schema** - Core pairing and device management system
3. **Dares & Prizes Models** - Challenge and reward data structures
4. **Points & Award Flow** - Scoring system and achievement tracking
5. **Data Sync** - Real-time synchronization between devices
6. **Validation & Error UX** - Input validation and user error handling
7. **Final Polish** - UI improvements and user experience refinements
8. **Cross-Module Wiring** - Integration testing and end-to-end functionality
9. **Deployment Guide** - Production-ready deployment instructions

### Development Principles

- **Test-Driven Development:** All features implemented with comprehensive test coverage
- **Real-time First:** Data synchronization as a core architectural principle
- **Role-based Design:** UI adapts dynamically based on user role (Darer vs Doer)
- **Mobile-Native:** Built with modern Android development practices (Compose, Kotlin)

## 📚 Documentation

- **[DEPLOYMENT.md](DEPLOYMENT.md)** - Complete deployment guide for hobby and production use
- **[CLAUDE.md](CLAUDE.md)** - Development guidelines and coding standards
- **API Documentation** - Available in `backend/src/controllers/` inline comments
- **Test Documentation** - Test descriptions and coverage in respective test files

## 🎮 User Flow Example

1. **Setup:** Deploy backend, install app on two phones
2. **Pairing:** Person A creates session as "Darer", shares session ID with Person B
3. **Joining:** Person B enters session ID and joins as "Dare Doer"
4. **Gaming:**
   - Darer creates dare: "Do 20 push-ups" (worth 50 points)
   - Doer sees dare notification, accepts challenge
   - Doer completes dare, submits for approval
   - Darer approves, Doer gets 50 points
   - Darer creates prize: "Choose next movie" (costs 100 points)
   - Doer redeems prize when they have enough points

## 🛠️ Technology Stack

**Mobile:**

- Kotlin + Jetpack Compose
- Material Design 3
- Retrofit (API client)
- Data synchronization client
- StateFlow (reactive state)

**Backend:**

- Node.js + Express
- SQLite database
- RESTful API design
- Migration-based schema

**DevOps:**

- Git with pre-commit hooks
- GitHub Actions CI/CD
- Android emulator testing
- Automated code formatting (ktlint, prettier)

## 🤝 Contributing

This project follows the guidelines in [CLAUDE.md](CLAUDE.md). Key principles:

- All changes must include tests
- Follow existing code style and patterns
- Keep commits focused and descriptive
- Real-time features must work across devices

## 📄 License

This project is available for personal and educational use. See individual files for specific licensing terms.

---

**Ready to start daring?** Check out [DEPLOYMENT.md](DEPLOYMENT.md) to get up and running in 15 minutes! 🚀
