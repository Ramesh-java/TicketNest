# TicketNest - Multi-Service Booking System

TicketNest is a comprehensive web-based booking platform built with Spring Boot that allows users to book tickets for buses, trains, and movies all in one place. The application features a modern web interface, secure payment processing, and email notifications.

## 🚀 Features

### Core Functionality
- **Multi-Service Booking**: Book tickets for buses, trains, and movies
- **User Authentication**: Secure signup and login system
- **Payment Integration**: Stripe payment gateway integration for secure transactions
- **Email Notifications**: Automated email notifications for bookings and contact form submissions
- **Ticket Management**: View and manage all your bookings in one place
- **Search & Filter**: Search for buses and trains by source, destination, and date
- **Seat Selection**: Interactive seat selection for buses and movies
- **Coach Selection**: Choose from different coach classes for train bookings

### Additional Features
- User dashboard with personalized experience
- Contact form with email integration
- Responsive web interface using Thymeleaf templates
- Order tracking and confirmation pages
- Payment success/failure handling

## 🛠️ Technology Stack

- **Backend Framework**: Spring Boot 3.4.3
- **Java Version**: 17
- **Build Tool**: Maven
- **Database**: MySQL 8
- **Template Engine**: Thymeleaf
- **Security**: Spring Security
- **Payment Gateway**: Stripe API
- **Email Service**: Spring Mail (SMTP)
- **API Documentation**: SpringDoc OpenAPI
- **Monitoring**: Spring Boot Actuator
- **Containerization**: Docker & Docker Compose

## 📋 Prerequisites

Before running this application, ensure you have the following installed:

- **Java JDK 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+** (or use Docker)
- **Docker** (optional, for containerized deployment)
- **Stripe Account** (for payment processing)
- **Gmail Account** (for email notifications)

## 🔧 Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd TicketNest-main
```

### 2. Database Setup

#### Option A: Using Docker (Recommended)

```bash
docker-compose up -d mysql
```

This will start a MySQL container with:
- Database name: `ticketnest`
- Root password: `1357`
- Port: `3306`

#### Option B: Manual MySQL Setup

1. Create a MySQL database:
```sql
CREATE DATABASE ticketnest;
```

2. Update database credentials in `src/main/resources/application.properties` if needed.

### 3. Configuration

Update the following environment variables or configuration files:

#### Email Configuration (`application.properties` or `application.yml`)
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=${smtp-passkey}  # Use Gmail App Password
```

#### Stripe Configuration
```properties
stripe.api.key=${api-key}  # Your Stripe API key
```

**Note**: For production, use environment variables or a secure configuration management system instead of hardcoding credentials.

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

#### Option A: Using Maven
```bash
mvn spring-boot:run
```

#### Option B: Using Docker Compose
```bash
docker-compose up
```

#### Option C: Using JAR file
```bash
java -jar target/BookingSystem-0.0.1-SNAPSHOT.jar
```

The application will start on **http://localhost:3434**

## 🐳 Docker Deployment

### Using Docker Compose

1. Update environment variables in `docker-compose.yml`:
   - `SPRING_MAIL_PASSWORD`: Your Gmail app password
   - `STRIPE_API_KEY`: Your Stripe API key

2. Build and run:
```bash
docker-compose up --build
```

This will start both MySQL and Spring Boot application containers.

### Using Dockerfile

```bash
docker build -t ticketnest .
docker run -p 3434:3434 ticketnest
```

## 📁 Project Structure

```
TicketNest-main/
├── src/
│   ├── main/
│   │   ├── java/com/example/bookingsystem/
|   |   |   ├── Config/               #Security
│   |   |   |   ├── CustomUserDetailsService.java
│   |   |   |       ├── JwtTokenFilter.java
│   |   |   |       ├── JwtTokenProvider.java
│   |   |   |       ├── SecurityUtils.java
│   |   |   |       └── WebConfig.java
│   │   │   ├── Controller/          # REST/Web controllers
│   │   │   │   ├── BusController.java
│   │   │   │   ├── MovieController.java
│   │   │   │   ├── TrainController.java
│   │   │   │   ├── TicketController.java
│   │   │   │   └── UserController.java
│   │   │   ├── Model/               # Entity models
│   │   │   │   ├── Bus/
│   │   │   │   ├── Movie/
│   │   │   │   ├── Train/
│   │   │   │   ├── Order.java
│   │   │   │   ├── Passenger.java
│   │   │   │   └── User.java
│   │   │   ├── Payment/             # Payment integration
│   │   │   ├── Repository/          # Data access layer
│   │   │   ├── Service/             # Business logic
│   │   │   └── Config.java          # Security configuration
│   │   └── resources/
│   │       ├── templates/           # Thymeleaf HTML templates
│   │       ├── static/              # Static resources (images, CSS, JS)
│   │       ├── application.properties
│   │       └── application.yml
│   └── test/                        # Test files
├── docker-compose.yml
├── Dockerfile
└── pom.xml
```

## 🔐 Security Configuration

CustomUserDetailsService
-   Loads user details from database
JwtTokenProvider
-   Generates & validates JWT tokens
JwtTokenFilter
-   Intercepts requests and validates JWT
SecurityUtils
-   Helper methods for security context

WebConfig
-   CORS & security configuration

Key Characteristics
-   Stateless authentication

-   Token-based authorization

-   CSRF disabled for API usage (dev mode)

-   Ready for role-based access control

⚠️ For production:
Enable stricter endpoint security & role rules.

## 💳 Payment Integration

The application integrates with Stripe for payment processing:
- Payment links are generated for each order
- Supports bus, train, and movie ticket payments
- Payment success/failure callbacks are handled

### Setting up Stripe:
1. Create a Stripe account at https://stripe.com
2. Get your API keys from the Stripe dashboard
3. Add the secret key to your configuration

## 📧 Email Configuration

The application uses Gmail SMTP for sending emails:
- Booking confirmations
- Contact form submissions

### Setting up Gmail SMTP:
1. Enable 2-Factor Authentication on your Gmail account
2. Generate an App Password: https://myaccount.google.com/apppasswords
3. Use the app password in your configuration

## 🌐 API Endpoints

### User Management
- `GET /` - Home page
- `GET /login` - Login page
- `GET /signup` - Signup page
- `POST /sign` - User registration
- `POST /log` - User login
- `GET /dashboard` - User dashboard
- `GET /user-ticket` - View user tickets

### Bus Booking
- `GET /bus` - List all buses
- `GET /search-bus` - Search buses by route and date
- `GET /seat/{id}` - View bus seats
- `GET /book` - Book bus tickets
- `POST /submitPassengers` - Submit passenger details

### Train Booking
- `GET /train` - List all trains
- `GET /search-train` - Search trains by route and date
- `GET /train-ticket/{trainId}` - View train coaches
- `GET /bookTicket` - Book train tickets
- `POST /submitTrainPassengers` - Submit train passenger details

### Movie Booking
- `GET /movie` - List all movies
- `GET /cinema/{id}` - View movie showtimes
- `GET /cinemaSeating` - View movie seating
- `GET /order` - Create movie ticket order

### Payment
- `GET /success` - Payment success page
- `GET /failed` - Payment failure page

### Other
- `GET /service` - Services page
- `GET /contact` - Contact page
- `POST /submit-contact` - Submit contact form

## 🧪 Testing

Run tests using Maven:
```bash
mvn test
```

## 📊 Monitoring

Spring Boot Actuator endpoints are available for monitoring:
- Health checks
- Application metrics
- Access via: `http://localhost:3434/actuator`

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure MySQL is running
   - Check database credentials in `application.properties`
   - Verify database `ticketnest` exists

2. **Email Not Sending**
   - Verify Gmail app password is correct
   - Check SMTP settings
   - Ensure 2FA is enabled on Gmail account

3. **Payment Link Not Generated**
   - Verify Stripe API key is correct
   - Check Stripe account status
   - Review application logs for errors

4. **Port Already in Use**
   - Change port in `application.properties`: `server.port=3434`
   - Or stop the process using port 3434

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📝 License

This project is open source and available under the MIT License.

## 👥 Authors

- Ramesh Nagappan

## 🙏 Acknowledgments

- Spring Boot community
- Stripe for payment processing
- Thymeleaf for templating engine

## 📞 Support

For support, email rameshnagappan07@gmail.com or use the contact form in the application.

---

**Note**: This is a development version. For production deployment, ensure:
- Proper security configuration
- Environment variables for sensitive data
- HTTPS enabled
- Database backups configured
- Monitoring and logging in place

