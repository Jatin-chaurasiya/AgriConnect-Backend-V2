# 🌾 AgriConnect – AI-Powered Agriculture Support Platform

AgriConnect is a full-stack agriculture support platform designed to help farmers make informed farming decisions through AI-powered crop recommendations, personalized cultivation planning, real-time weather updates, and agricultural services.

The platform connects **Farmers, Service Providers, and Administrators** through a centralized system, making agricultural information and services more accessible.

**🌐 Live Demo:** https://agriconnect.jatindev.xyz/

**💻 Backend Repository:** https://github.com/Jatin-chaurasiya/AgriConnect-Backend-V2

---

## 📸 Application Screenshots

<!-- Add your project screenshots here -->

### Home Page
![AgriConnect Home Page](screenshots/DashBoard.png)

### AI Crop Planner
![Crop Planner](screenshots/cropPlanner.png)

### Weather Dashboard
![Weather Dashboard](screenshots/Weather.png)

### Farmer Dashboard
![Farmer Dashboard](screenshots/Farmer_Dashboard.png)

---

## ✨ Key Features

### 🌱 1. AI-Powered Crop Recommendation
- Recommends the **top 3 suitable crops** based on agricultural and environmental conditions.
- Uses soil type, season, irrigation, previous crop, and weather parameters.
- Integrates a machine learning prediction service with the Spring Boot backend.
- Helps farmers identify suitable crops before cultivation.

### 🤖 2. Personalized AI Crop Planner
- Allows farmers to select a crop from the recommended results.
- Generates personalized cultivation plans using AI.
- Considers location, soil type, season, weather conditions, land area, and farming budget.
- Provides crop suitability analysis, cultivation guidance, and farming recommendations.
- Supports downloading the generated cultivation report.

### 🌦 3. Real-Time Weather Information
- Fetches real-time weather information using OpenWeather API.
- Supports location-based weather updates.
- Uses browser geolocation to identify the farmer's current location.
- Provides temperature, humidity, rainfall, and other weather information.
- Displays farming-friendly weather insights.

### 💬 4. AI Virtual Farming Assistant
- Integrated with Groq LLM for AI-powered agricultural assistance.
- Answers farming-related questions.
- Provides guidance about crops, cultivation practices, and agricultural information.

### 📢 5. Government Schemes
- Displays agriculture-related government schemes.
- Provides scheme descriptions, eligibility, and benefits.
- Supports searching and filtering available schemes.
- Helps farmers discover relevant government assistance programs.

### 👨‍🌾 6. Farmer Management
- Dedicated farmer registration and login.
- Personalized farmer dashboard.
- Profile management and profile image uploads using Cloudinary.
- Access to crop recommendations, weather, schemes, and agricultural services.
- View and manage service bookings.

### 🛠 7. Service Provider Management
- Dedicated service provider registration and login.
- Provider profile and service management.
- Admin-based provider verification.
- Service activation and deactivation.
- Receive and manage customer service bookings.
- Notification support for important service updates.

### 📅 8. Agricultural Service Booking
- Farmers can browse and book available agricultural services.
- Service providers can manage incoming bookings.
- Admin can manage bookings and service availability.
- Supports booking status management and cancellation workflows.

### 🔐 9. Authentication & Role-Based Authorization
- JWT-based authentication and authorization.
- BCrypt password hashing for secure password storage.
- Role-based access for Farmers, Service Providers, and Admins.
- Protected REST APIs using Spring Security.
- Separate access permissions for different user roles.

### 🔔 10. Notifications & Email Integration
- In-app notifications for important platform activities.
- Email notifications for relevant booking and account-related updates.
- Notifications for administrative actions affecting users and services.

### 👨‍💼 11. Admin Dashboard
- Centralized administration of the platform.
- Manage and monitor farmers and service providers.
- Activate and deactivate user accounts.
- Verify service providers.
- Manage agricultural services and their availability.
- Handle booking-related operations.
- Communicate important administrative actions through notifications.

### 🌍 12. Location & Multilingual Support
- Location-based agricultural information.
- State, district, and village selection using LGD location data.
- Weather updates based on geographical location.
- Multilingual agricultural information to improve accessibility.

---

## 🛠 Tech Stack

| Category | Technologies |
|---|---|
| Frontend | React.js, Vite, JavaScript |
| Styling | Tailwind CSS, Bootstrap |
| API Integration | Axios, REST APIs |
| State Management | React Hooks, useReducer |
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Machine Learning | Python, CatBoost, FastAPI |
| AI Integration | Groq API, Gemini API |
| Weather API | OpenWeather API |
| Image Storage | Cloudinary |
| Deployment | Netlify, Railway |
| Build Tool | Maven |
| Version Control | Git, GitHub |

---

## 🏗 System Architecture

AgriConnect follows a client-server architecture with separate frontend, backend, database, and AI services.

1. **React Frontend:** Handles user interactions, dashboards, forms, and API communication.
2. **Spring Boot Backend:** Manages business logic, authentication, authorization, and REST APIs.
3. **MySQL Database:** Stores user information, profiles, bookings, services, and other application data.
4. **Machine Learning Service:** Uses Python, FastAPI, and CatBoost for crop recommendation.
5. **AI Services:** Integrates LLM APIs for personalized cultivation planning and conversational agricultural assistance.
6. **External Services:** Uses OpenWeather for weather information and Cloudinary for image storage.

---

## 🔑 Environment Variables

Configure the following environment variables before running the backend.

```env
JWT_SECRET=your_secret_key

WEATHER_API=your_openweather_api_key

GROQ_API_KEY=your_groq_api_key

GEMINI_API_KEY=your_gemini_api_key

MYSQLHOST=your_database_host
MYSQLPORT=3306
MYSQLDATABASE=your_database_name
MYSQLUSER=your_username
MYSQLPASSWORD=your_password
```

Configure frontend API base URLs according to your backend deployment.

**Note:** Never commit API keys, database credentials, or other sensitive configuration values to GitHub.

---

## 🚀 Local Installation

### 1. Clone the Repository

```bash
git clone https://github.com/Jatin-chaurasiya/AgriConnect-Backend-V2.git

cd AgriConnect-Backend-V2
```

### 2. Configure Environment Variables

Create the required environment configuration and add your database credentials and API keys.

### 3. Build the Backend

```bash
./mvnw clean install
```

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

The Spring Boot backend will start on the configured port.

### 5. Run the Frontend

Clone the frontend repository, install dependencies, configure the backend API URL, and start the development server.

```bash
npm install
npm run dev
```

---

## 🔒 Security Implementation

- JWT-based stateless authentication.
- BCrypt password hashing.
- Spring Security authorization.
- Role-based API access control.
- Protected backend endpoints.
- Environment-based secret management.
- Secure separation of user roles and permissions.

---

## 🔮 Future Enhancements

- Farmer marketplace for agricultural products.
- AI-based crop price prediction.
- Advanced farm management and analytics dashboard.
- Additional agricultural intelligence and advisory features.

---

## 👨‍💻 Author

**Jatin Chaurasiya**

B.Tech CSE (AI & ML) | Full Stack Developer

- GitHub: https://github.com/Jatin-chaurasiya
- Portfolio: https://jatindev.xyz

---

## 📄 License

This project is developed for educational, research, and portfolio purposes.