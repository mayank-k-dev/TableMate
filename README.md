##🍽️ **TableMate – Restaurant Table Reservation and Menu Management System**

A full-stack web application developed to simplify restaurant operations through menu management, dining table management, customer management, and restaurant table reservations.

Domain: Food Service / Hospitality

⸻

1. Project Overview

TableMate is a restaurant operations management system designed to maintain menu categories, menu items, dining tables, customer information, and table reservations through a centralized web application.

The system replaces manual reservation registers and disconnected restaurant records with a digital platform that provides organized data management, reservation tracking, and table availability monitoring.

The application uses Angular for the frontend, Java Spring Boot for backend REST APIs, and MySQL for persistent data storage.

2. Problem Statement

Restaurants often coordinate table bookings, menu availability, and customer information using calls and paper-based records.

This can result in:

* Scheduling conflicts and overlapping reservations.
* Difficulty tracking table availability.
* Inconsistent menu and customer records.
* Manual effort in managing reservations and restaurant operations.

TableMate addresses these challenges through a centralized restaurant management application.

3. Proposed Solution

The proposed system provides a web-based platform to:

* Manage restaurant menu categories and menu items.
* Maintain dining table information and seating capacity.
* Store and manage customer details.
* Create, update, view, and cancel table reservations.
* Check reservation time-slot conflicts.
* Monitor table availability and reservation status.

Project scope: The application focuses on restaurant reservations and menu management. Online ordering, payment processing, and delivery integration are excluded.

4. Key Features and Modules

Module	Functionality
Dashboard	Overview of restaurant operations and reservations
Menu Categories	Create, view, update, and delete categories
Menu Items	Manage item codes, names, prices, categories, and availability
Dining Tables	Manage table details, seating capacity, and status
Customers	Maintain customer information
Reservations	Manage bookings, reservation time slots, guest details, and status

Reservation Management

The reservation module supports:

* Creating and viewing reservations.
* Updating reservation details.
* Cancelling or changing reservation status.
* Checking overlapping reservation time intervals.
* Validating guest count against table capacity.

5. Technology Stack

Layer	Technologies
Frontend	Angular, TypeScript, HTML, CSS
Backend	Java, Spring Boot
API Communication	REST APIs, JSON, HTTP
Database	MySQL
ORM / Persistence	Spring Data JPA, Hibernate
Build Tool	Maven
API Testing	Postman
Database Management	MySQL Workbench
Version Control	Git and GitHub

6. System Architecture

The application follows a three-tier architecture.

1. Presentation Layer: Angular components, routing, forms, and HttpClient services.
2. Application Layer: Spring Boot REST controllers, service classes, and repository interfaces.
3. Database Layer: MySQL relational database with primary-key and foreign-key relationships.

Application Flow

Angular Frontend → Spring Boot REST API → Service Layer → Repository Layer → MySQL Database

The backend returns JSON responses to the Angular frontend.

7. Database Design

The application uses the following five main entities:

Entity / Table	Purpose
menu_category	Stores menu category information
menu_item	Stores menu items and their category relationship
dining_table	Stores dining table details and capacity
customer	Stores customer information
reservation	Stores table reservation details and relationships

Entity Relationships

* One menu category can contain multiple menu items.
* Each menu item belongs to one menu category.
* One dining table can have multiple reservations at different times.
* One customer can make multiple reservations.
* Each reservation is associated with a customer and a dining table.

Primary keys and foreign keys maintain relational integrity between the tables.

## Database ER Diagram

The following Entity Relationship (ER) diagram
illustrates the database structure of TableMate,
including its five main entities, primary keys,
foreign keys, and one-to-many relationships.

<img width="866" height="751" alt="tablemate_er_diagram" src="https://github.com/user-attachments/assets/13ed2926-95cb-4f4b-8156-e8415e0c2509" />


8. REST API Endpoints

The backend exposes REST APIs for the five main resources.

Resource	Endpoint
Menu Categories	/api/menu-categories
Menu Items	/api/menu-items
Dining Tables	/api/dining-tables
Customers	/api/customers
Reservations	/api/reservations

The API supports the applicable CRUD operations:

HTTP Method	Operation
GET	Retrieve records
POST	Create a new record
PUT	Update an existing record
DELETE	Delete a permitted record

Example local API endpoint:

http://localhost:8080/api/menu-items

9. Installation and Execution

Prerequisites

Install the following before running the application:

* Java Development Kit (JDK)
* Apache Maven
* Node.js and npm
* Angular CLI
* MySQL Server
* MySQL Workbench

Step 1: Clone the Repository

git clone https://github.com/mayank-k-dev/TableMate.git
cd TableMate

Step 2: Configure the Database

1. Start MySQL Server.
2. Create the database:

CREATE DATABASE restaurant_db;

3. Execute the SQL schema and sample-data scripts provided in the database folder.
4. Configure the database connection in the backend’s application.properties file.

Use your own local database credentials. Do not commit passwords or other secrets to GitHub.

Step 3: Run the Spring Boot Backend

Open a terminal:

cd restaurant-backend
mvn spring-boot:run

The backend runs at:

http://localhost:8080

If Maven is not configured in PATH, use the Maven installation’s full executable path.

Step 4: Run the Angular Frontend

Open another terminal:

cd restaurant-frontend
npm install
ng serve

Open the application in your browser:

http://localhost:4200

10. Testing and Validation

The application was tested using Postman, Angular UI interactions, and MySQL Workbench.

API Testing

* GET – Retrieve records.
  <img width="1920" height="1080" alt="Screenshot 2026-11-28 204802" src="https://github.com/user-attachments/assets/1a312c23-8ac6-43e9-b523-b1590ff93cb3" />

* POST – Create records.
  <img width="1920" height="1080" alt="Screenshot 2026-11-28 205723" src="https://github.com/user-attachments/assets/ff191ce9-7dff-4a09-8c9d-4bf68d2beffd" />

* PUT – Update records.
  <img width="1920" height="1080" alt="Screenshot 2026-11-28 210123" src="https://github.com/user-attachments/assets/819fa9dc-709f-4337-bafe-b3fdc674eecd" />

* DELETE – Delete permitted records.
  <img width="1920" height="1080" alt="Screenshot 2026-11-28 210210" src="https://github.com/user-attachments/assets/fc1f8617-b144-43f1-b748-1f0d9fec39ee" />


Functional Testing

* Creating and editing menu categories and menu items.
* Managing dining tables and seating capacity.
* Creating and updating customer records.
* Creating and cancelling reservations.
* Checking reservation time-slot conflicts.
* Validating reservation guest count against table capacity.

Database Verification

MySQL Workbench was used to verify:

* Record insertion.
* Updated field values.
* Record deletion or status changes.
* Table relationships and stored data.

11. Project Screenshots

Screenshots demonstrating the application and its implementation are available in the screenshots folder.

Suggested evidence:

1. Project setup and folder structure.
2. Angular dashboard and navigation.
3. Create operation.
4. Read/list operation.
5. Update operation.
6. Delete or status-change operation.
7. Postman API request and response.
8. MySQL database tables and sample records.

12. Repository Structure

TableMate/
│
├── database/
│   └── SQL schema and sample data
│
├── postman/
│   └── Postman collection
│
├── restaurant-backend/
│   ├── src/
│   └── pom.xml
│
├── restaurant-frontend/
│   ├── src/
│   └── package.json
│
├── screenshots/
│   └── Project screenshots
│
├── README.md
├── START_HERE_WINDOWS.md
└── .gitignore

13. Future Enhancements

* Role-based access for administrators and restaurant staff.
* Email or SMS reservation notifications.
* Advanced reservation analytics and reporting.
* Improved table availability visualization.

14. Conclusion

TableMate provides a centralized solution for restaurant table reservation and menu management. By integrating Angular, Spring Boot, and MySQL, the application demonstrates full-stack development, REST API integration, relational database management, and CRUD operations.

⸻

Developed as part of the L&T EduTech Full Stack Web Development Project.

GitHub Repository: https://github.com/mayank-k-dev/TableMate
