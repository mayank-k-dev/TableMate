# START HERE (Windows)

## A. Install/check prerequisites
Open PowerShell or VS Code Terminal and check:

```powershell
java -version
node -v
npm -v
mvn -v
```

Use JDK 17 or newer, Node.js 22.12+ (Angular 21 compatible), and Maven 3.6.3+.

## B. Configure MySQL
1. Open MySQL Workbench and connect to your local MySQL server.
2. Open and execute `database/schema.sql`.
3. Open `restaurant-backend/src/main/resources/application.properties`.
4. Change the default password `root` if your MySQL password differs. Better: set environment variables `DB_USERNAME` and `DB_PASSWORD` in your terminal.

Example PowerShell session:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

## C. Start backend (Terminal 1)

```powershell
cd RestaurantManagementSystem\restaurant-backend
mvn spring-boot:run
```

Wait until the console says the application has started. Check `http://localhost:8080/api/health` in your browser.

## D. Start frontend (Terminal 2)

```powershell
cd RestaurantManagementSystem\restaurant-frontend
npm install
npm start
```

Open `http://localhost:4200`.

## E. If something fails
- `mvn is not recognized`: install Apache Maven and add its `bin` directory to PATH, then restart the terminal.
- `npm is not recognized`: install Node.js LTS and restart the terminal.
- MySQL connection refused: start MySQL Server and check port 3306.
- Access denied: update DB_USERNAME / DB_PASSWORD.
- Port 8080 already in use: stop the other process or change `server.port` in application.properties.
- Angular install errors: check `node -v`; Angular 21 requires a supported Node version listed at https://angular.dev/reference/versions.

## F. First demo data
1. Create a customer from Customers.
2. Create at least two tables from Dining tables.
3. Create a menu category, then menu items.
4. Open Reservations, choose a date/time, check availability, choose a table and confirm.
5. Try a second overlapping booking on the same table; it should be rejected.
6. Cancel the first booking; that time should become available again.
