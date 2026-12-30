# Money Transfer System — Frontend Integration

## What was added
- A responsive Monetra banking interface served directly by Spring Boot.
- Sign-in and account registration screens.
- Authenticated overview with account balance and account ID.
- Deposit and withdrawal actions.
- Money transfer with recipient ID and confirmation.
- Transaction history and recent activity.
- JWT bearer-token handling in the browser.
- `GET /api/user/profile` endpoint so the frontend can retrieve the logged-in user's ID, name, email, and balance.

## Run
1. Open the `springsecurity_application` folder in IntelliJ IDEA.
2. Make sure MySQL is running and the database configured in `src/main/resources/application.properties` exists.
3. Run `SpringsecurityApplication`.
4. Open `http://localhost:8080/` in your browser.
5. Register a user, then sign in.

The frontend is stored under `src/main/resources/static`, so it is served by the same Spring Boot application and uses same-origin API requests.

## Important notes
- The frontend uses the API routes present in this project: `/api/auth/register`, `/api/auth/login`, `/api/user/balance`, `/api/user/deposit/{amount}`, `/api/user/withdraw/{amount}`, `/api/user/transfer/{fromId}/{toId}/{amount}`, and `/api/user/history`.
- The frontend expects the login endpoint to return the JWT as a plain string, matching the current `AuthController`.
- The current backend's user-facing transfer API requires the recipient's numeric account ID.
- Maven packaging could not be verified in the preparation environment because the supplied ZIP does not include `.mvn/wrapper/maven-wrapper.properties` and Maven is not installed here. The Java source changes are limited to adding the authenticated profile endpoint.
