Wallet Backend Service
This is a production-ready Wallet Backend Service built with Java 21, Spring Boot 3, and PostgreSQL. It supports atomic transfers, idempotency, and IP-based rate limiting.

🚀 Setup Instructions
1. Prerequisites
Java 21 installed.

PostgreSQL running locally or via Docker.

Maven (or use the provided ./mvnw).

2. Database Configuration
Create a database named testwallet_db in PostgreSQL. Update src/main/resources/application.properties if your database credentials differ from:

Username: postgres

Password: root

3. Run the Application
From the project root, run:

Bash

./mvnw spring-boot:run
The application will start on http://localhost:8080.

🔐 Security & Authentication
SecuritySeeder Component
To make testing easier, the application includes a SecuritySeeder class. On startup, it automatically checks the database and creates an initial administrative user:

Email: admin@example.com

Password: ChangeMe123!

Authentication Flow
Login: Send a POST request to /auth/login with the credentials above.

Obtain Token: The API returns a accessToken (JWT).

Authorize: Add this token to the Header of every subsequent request as follows:

Key: Authorization

Value: Bearer <your_token_here>


Testing the Application
1. How to Run Unit Tests
Unit tests use Mockito to test business logic (like balance checks) in isolation.

IntelliJ: Open WalletServiceTest, and click the green arrow ▶️ in the left gutter.

Terminal:

Bash

mvn test -Dtest=WalletServiceTest



2. How to Run Integration Tests
Integration tests start the full Spring context and verify the database interactions.

IntelliJ: Right-click WalletIntegrationTest and select Run.

Terminal:

Bash

mvn test -Dtest=WalletIntegrationTest
🛠 API Test Examples (cURL & PowerShell)
1. Login to get Bearer Token
Terminal (Bash/cURL):

Bash

curl -X POST "http://localhost:8080/auth/login" \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@example.com", "password":"ChangeMe123!"}'
2. Create a Wallet
Terminal (cURL):

Bash

curl -X POST "http://localhost:8080/wallets" \
     -H "Authorization: Bearer <token>"


3. Credit a Wallet
PowerShell (Invoke-RestMethod):

PowerShell

Invoke-RestMethod `
  -Method POST `
  -Uri "http://localhost:8080/transactions" `
  -Headers @{ Authorization = "Bearer <token>"; "Content-Type" = "application/json" } `
  -Body (@{
    walletId = "e13d9e4d-a69d-4ee3-a1c8-2583d470783d"
    amount = 5000
    type = "CREDIT"
    idempotencyKey = "unique-key-101"
  } | ConvertTo-Json)



4. Transfer Money (Atomic)
PowerShell (Invoke-RestMethod):

PowerShell

Invoke-RestMethod `
  -Method POST `
  -Uri "http://localhost:8080/transactions/transfer" `
  -Headers @{ Authorization = "Bearer <token>"; "Content-Type" = "application/json" } `
  -Body (@{
      fromId = "28dd86b5-d9f9-40dc-9209-a77fcdcbffe6"
      toId = "e13d9e4d-a69d-4ee3-a1c8-2583d470783d"
      amount = 500
      idempotencyKey = "unique-key-102"
  } | ConvertTo-Json)


5. Get Wallet Balance
Terminal (cURL):

Bash

curl -X GET "http://localhost:8080/wallets/e13d9e4d-a69d-4ee3-a1c8-2583d470783d" \
     -H "Authorization: Bearer <token>"


📝 Technical Features Summary
Minor Units: Amounts are handled as Integer (cents/kobo) to prevent floating-point math errors.

Idempotency: Re-using an idempotencyKey will trigger a 409 Conflict error, preventing duplicate transactions.

Rate Limiting: Users are limited by IP address (Bucket4j) to prevent API abuse.