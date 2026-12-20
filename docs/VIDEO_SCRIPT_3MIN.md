# 3-Minute Submission Video Script (mapped to the review criteria)

The review looks at five things. Each section below says which one it covers, so say the highlighted phrases out loud. Reviewers, and the AI review, listen for them.

| Criterion | Where in the video |
|---|---|
| Demonstrating agentic IDE usage | Section 2 |
| Core deliverables (API design) | Section 3 |
| Application is working | Section 4 |
| Best practices | Section 5 |
| Deployability (optional) | Section 6 |

Total: about 3:00. About 430 spoken words. Rehearse once with a timer.

## Before recording
- Start the database and the app (commands in `docs/VIDEO_SCRIPT.md`).
- Register and log in once in Swagger beforehand, so the demo only needs to paste the token.
- Open these tabs: IBM Bob with the project, `docs/openapi.json` or Swagger UI, Swagger UI, the GitHub PR page, and a terminal with the test output ready.
- Browser zoom 125%.

---

## 1. Opening (0:00 to 0:15)
**Show:** your face or the PPT title slide.

> "Hi, I'm Mayuri Galani. For my capstone I built the backend for an e-commerce bookstore using IBM Bob as my agentic IDE. I'll show how I used Bob, the API design, a live demo, and the engineering practices."

## 2. Agentic IDE usage (0:15 to 0:55) [criterion: agentic IDE]
**Show:** the Bob chat history, then the project tree.

> "I started by giving Bob the capstone wireframes and use case, and asked it to identify the entities and the features: users, products, categories, brands, cart, addresses and orders.
>
> Then I worked with Bob step by step. It generated the Spring Boot project, the data model and the repositories, the services for checkout, gift points and cancellation, the controllers, and the unit tests.
>
> Bob didn't only write code. It ran the Maven build, found that Lombok wasn't working on the newer JDK, and fixed the build configuration. It set up a local PostgreSQL, started the application, and ran an end-to-end test script against it.
>
> My role was to set the requirements and review the results, such as deciding how gift points are earned and when an order can be cancelled."

## 3. API design (0:55 to 1:25) [criterion: core deliverables]
**Show:** `docs/openapi.json` in Swagger UI, scrolling through the endpoint groups.

> "The API covers the full customer journey from the slides: register and login, categories, brands and products with a tentative delivery date, related products, cart, delivery addresses, checkout with a card and gift points, order history, Buy Again, recommendations, and cancel within 48 hours.
>
> The OpenAPI specification is generated from the code and saved in the repo. The code is in clear layers: entities, repositories, services, and a controller, with validated request objects."

## 4. Working application (1:25 to 2:25) [criterion: application is working]
**Show:** Swagger UI. Token already pasted via **Authorize**.

> "Let me show it running against PostgreSQL."

Do these quickly, about 8 seconds each:
1. `GET /api/products?categoryId=2` - "Browse a category. Each book shows its delivery date."
2. `POST /api/cart/items` with `{"productId":1,"quantity":2}` - "Add to the basket."
3. `POST /api/addresses` - "Choose a delivery address."
4. `POST /api/orders` with `{"addressId":<id>,"paymentMethod":"CREDIT_CARD","cardNumber":"4111111111111111","redeemPoints":0}` - "Pay by credit card. The order is confirmed, and only the last four digits come back."
5. `GET /api/me/buy-again` - "Buy Again and recommendations now use my order history."
6. `POST /api/orders/{id}/cancel` - "Within 48 hours I can cancel, and stock and points are restored."

> "I also ran 40 end-to-end checks, including error cases and the 48-hour rule, and all of them pass."

**Show:** the test output "PASS: 40, FAIL: 0" or the `mvn test` result.

## 5. Best practices (2:25 to 2:45) [criterion: best practices]
**Show:** `application.properties`, then the GitHub PR page.

> "On best practices: secrets come from environment variables, never from code. Users log in with signed JWT tokens and passwords are hashed with BCrypt. Inputs are validated, the server only listens on localhost, errors never leak internals, and only the last four card digits are stored. Stock and points are updated under database locks to prevent overselling. The work is in a feature branch with a pull request, and pushes are scanned for secrets."

## 6. Deployability and close (2:45 to 3:00) [criterion: deployability]
**Show:** the README, then the GitHub repo.

> "It builds into a single executable jar, and all configuration comes from environment variables, so it's ready to containerize and deploy to a cluster. The code and README are on my GitHub: github.com/mayuGalani/FDP_CapStone_Project. Thank you."

---

## What to put in the submission text field
```
GitHub: https://github.com/mayuGalani/FDP_CapStone_Project
Branch: feature/api-implementation (PR into main)
```

## Be honest in the video
- It has been run locally on PostgreSQL only. Say "ready to containerize", not "deployed".
- The ICA test-case step is separate. Mention it only if you have done it.
- Say "Bob" for the things Bob did in your session. Don't claim anything you didn't do.

## Tips to score higher on each criterion
- **Agentic IDE:** show the actual Bob chat on screen, not just describe it. Show one prompt and one result.
- **API design:** name the endpoint groups and show the OpenAPI file, not just Swagger.
- **Working:** show real responses on screen, including one error case such as a bad card number returning 400.
- **Best practices:** mention security, validation, tests, and the PR in one breath, as above.
- **Deployability:** it is optional. A Dockerfile would strengthen it. I can add one that follows the Red Hat UBI minimal image rule if you want it.
