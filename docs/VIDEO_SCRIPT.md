# Capstone Presentation Pitch and Video Script

Target length: about 8 to 9 minutes. Speak the text in quotes. Lines starting with **[Screen]** are what to show.

---

## Before you hit record (2 min checklist)
1. Start the database and the app (see README, or the commands below).
2. Open these tabs: the capstone PPT (slides 3, 11, 12), IBM Bob with the project open, Swagger UI at http://127.0.0.1:8080/swagger-ui.html, GitHub repo https://github.com/mayuGalani/FDP_CapStone_Project, and a terminal.
3. Register a fresh user in Swagger beforehand only if you want a shortcut. Otherwise do it live.
4. Close notifications. Use a screen size of 1080p.

Start commands:
```powershell
cd C:\Users\MayuriGalani\.bob\playground\ecommerce-backend
.\.localdb\pgsql\bin\pg_ctl.exe -D .localdb\data -l .localdb\pg.log -o "-c listen_addresses=127.0.0.1" start
Invoke-Expression (Get-Content .localdb\local.env.ps1 -Raw)
& "$env:JAVA_HOME\bin\java.exe" -jar target\ebookstore-0.0.1-SNAPSHOT.jar
```

---

## 30-second elevator pitch
"I built the backend for an online bookstore using IBM Bob as my AI pair engineer. A customer can register, browse books by category and brand, fill a cart, pay by card with gift points, and cancel within 48 hours. Bob helped me go from the wireframes to a tested Spring Boot and PostgreSQL API, with security built in from the start: JWT login, no secrets in code, and only the last four card digits stored. It is pushed to GitHub and ready for review."

---

## Video script

### 1. Introduction (0:00 to 0:40)
**[Screen]** PPT slide 2, then slide 3.

"Hi, I'm Mayuri Galani. This is my AI Specialist capstone. The goal was to build the backend for an e-commerce bookstore using an agentic IDE, and to show how AI changes the way I design, build and test. I used IBM Bob. The use case on this slide is the customer journey: log in, browse the catalogue, add to the basket, pay, and cancel within 48 hours."

### 2. Approach and architecture (0:40 to 1:40)
**[Screen]** PPT slide 11, then the README section "Business rules".

"I followed the workflow from the capstone: analyse the wireframes, generate the API, generate the Spring Boot code, configure PostgreSQL, run, test, and check in to Git.

The stack is Java 21, Spring Boot, Spring Data JPA, PostgreSQL, and springdoc for the OpenAPI spec.

I kept the layers separate. Entities and repositories handle data. Services hold the business rules. A single controller exposes the API. A global exception handler makes sure clients only ever see generic error messages."

### 3. How I used Bob (1:40 to 3:00)
**[Screen]** IBM Bob chat history and the project tree.

"Here is where Bob made the difference.
- I gave Bob the wireframes and the use case and had it identify the entities: user, product, category, brand, cart item, address, and order.
- Bob generated the data model and repositories, including the database locks that stop two customers buying the last copy of a book.
- Bob wrote the services for checkout, gift points, recommendations and the 48-hour cancellation rule.
- Bob also caught problems as it went. For example, the Lombok setup failed on the new JDK. Bob traced it to annotation processing and fixed the build.
- And it ran the application and tests for me, so I was checking results instead of writing boilerplate.

I stayed in control of the design decisions: for example, how gift points are earned, and what counts as a valid cancellation."

### 4. Security built in (3:00 to 3:50)
**[Screen]** `application.properties` and `SecurityConfig.java`.

"Security was a requirement from the start, not an afterthought.
- Secrets, meaning the database password and the JWT key, come from environment variables. Nothing is hardcoded or committed.
- Users log in and get a signed JWT. Every endpoint except register, login and the API docs requires it.
- Passwords are hashed with BCrypt.
- The server only listens on localhost.
- Card numbers are checked and only the last four digits are ever saved.
- Error messages never leak stack traces or system details."

### 5. Live demo (3:50 to 6:40)
**[Screen]** Swagger UI at http://127.0.0.1:8080/swagger-ui.html.

"Let's run it. The app is running against PostgreSQL."

1. **Register and log in.** Run `POST /api/auth/register` with `{"email":"demo@example.com","password":"Str0ng-Passw0rd!","name":"Demo"}`, then `POST /api/auth/login`. Copy the token, click **Authorize**, paste, close.
   "I register, log in, and authorize with the token."
2. **Prove security.** Open a new private tab and call `/api/categories` with no token, or show a 401 from curl.
   "Without a token the API returns 401."
3. **Catalogue.** Run `GET /api/categories`, `GET /api/products?categoryId=2`, `GET /api/products/1/related`.
   "Browse by category and brand. Every product shows a tentative delivery date, and related products appear for selection."
4. **Cart.** Run `POST /api/cart/items` with `{"productId":1,"quantity":2}`, then `GET /api/cart`.
   "Add to the basket. Stock is checked, so I can't add more than exists."
5. **Address and checkout.** Run `POST /api/addresses` with `{"line1":"1 Main St","city":"Pune","postalCode":"411001","country":"India"}`, then `POST /api/orders` with `{"addressId":<id>,"paymentMethod":"CREDIT_CARD","cardNumber":"4111111111111111","redeemPoints":0}`.
   "I pick the delivery address, choose credit card, and pay. The response confirms the purchase. Notice only the last four digits, 1111, come back."
6. **After purchase.** Run `GET /api/orders`, `GET /api/me/buy-again`, `GET /api/me/recommendations`, `GET /api/me`.
   "Order history, a Buy Again list, recommendations based on what I bought, and my gift points have increased."
7. **Cancel.** Run `POST /api/orders/{id}/cancel`.
   "Within 48 hours I can cancel. Stock goes back on the shelf and the points are reversed. Cancelling again is rejected."
8. **Show the database (optional).** In the terminal:
   ```powershell
   $env:PGPASSWORD=$env:DB_PASSWORD
   .\.localdb\pgsql\bin\psql.exe -h 127.0.0.1 -U ebookstore -d ebookstore -c "select id,status,card_last4,total_paid from orders"
   ```
   "In PostgreSQL the order is saved, with only the last four card digits."

### 6. Testing (6:40 to 7:30)
**[Screen]** Terminal running the tests, then the smoke-test output.

"I tested at two levels.
First, unit tests for the checkout and cancel rules: stock, points, a bad card, and the 48-hour limit. All pass in the Maven build.
Second, I ran 40 end-to-end checks against the live API covering the whole journey, including error cases and a simulated 48-hour expiry. All 40 passed."

Run: `mvn test` or show the saved result "PASS: 40, FAIL: 0".

### 7. Git check-in (7:30 to 8:10)
**[Screen]** GitHub repo, branch `feature/api-implementation`, then the pull request page.

"The code is on my GitHub in the branch feature/api-implementation, with a pull request into main. It includes the source, tests, the OpenAPI spec in docs/openapi.json, and a README with setup steps. Secrets and the local database are excluded by .gitignore, and every push is scanned for secrets."

### 8. Reflection and close (8:10 to 8:50)
**[Screen]** Back to the slide, or your face.

"What I learned: the AI is fastest when I give it clear requirements and then review its work. It handled boilerplate, found a build issue, and ran the tests. I focused on the rules and the design.

Next steps are test generation with the ICA agent, deployment to a cloud cluster, and a front end on top of this API.

Thank you for watching."

---

## Likely questions, with short answers
- **Why JWT?** Stateless and fits a REST API. Tokens expire after 60 minutes.
- **How do you prevent overselling?** Row locks on products and users during checkout and cancel, so concurrent orders can't take the same stock or points.
- **How are gift points earned?** 1 point per 10 currency units paid, and 1 point is worth 1 unit when redeemed. I chose this rate because the brief didn't specify one.
- **Why don't you store the card?** Storing card data is a compliance risk. The app is a demo and keeps only the last four digits.
- **What would you add for production?** A real payment gateway, HTTPS, rate limiting, an admin API for stock, migrations with Flyway, and cloud deployment.

## Recording tips
- Rehearse the demo once, then record. Keep the video under 10 minutes.
- Zoom the browser to 125% so the text is readable.
- Speak while you click, and pause for a second when the response appears.
