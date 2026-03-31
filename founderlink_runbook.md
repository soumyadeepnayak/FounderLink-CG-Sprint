# FounderLink — Complete Runbook

> **FundingStage valid values**: `IDEA` · `MVP` · `EARLY_TRACTION` · `SCALING`

---

## STEP 1 — Build All JAR Files

Run from the **project root** (`Sprint working - Copy\`):

```cmd
for /d %d in (founderlink-*) do (cd %d && mvnw.cmd clean package -DskipTests && cd ..)
```

> Each service's JAR lands in `<service>/target/*.jar`. **Must run before every `docker-compose up --build`.**

---

## STEP 2 — Start All Containers

```cmd
docker-compose up --build -d
```

```cmd
docker ps                                    # check all containers are Up
docker logs -f founderlink-auth-service      # tail logs for a specific service
docker-compose down                          # stop everything
```

---

## STEP 3 — Port Map

| Container | Service | Port | URL |
|-----------|---------|------|-----|
| `founderlink-mysql` | MySQL DB | 3306 | — |
| `founderlink-rabbitmq` | Message Broker | 5672 / **15672** | http://localhost:15672 |
| `founderlink-zipkin` | Tracing | **9411** | http://localhost:9411 |
| `founderlink-sonarqube` | Code Quality | **9000** | http://localhost:9000 |
| `founderlink-loki` | Log Aggregation | 3100 | internal |
| `founderlink-grafana` | Dashboards | **3000** | http://localhost:3000 |
| `founderlink-config-server` | Config Server | **6001** | http://localhost:6001/actuator/health |
| `founderlink-eureka-server` | Service Registry | **6002** | http://localhost:6002 |
| `founderlink-api-gateway` | API Gateway | **6003** | http://localhost:6003 |
| `founderlink-auth-service` | Auth | **6004** | http://localhost:6004/swagger-ui.html |
| `founderlink-user-service` | User Profiles | **6005** | http://localhost:6005/swagger-ui.html |
| `founderlink-startup-service` | Startups | **6006** | http://localhost:6006/swagger-ui.html |
| `founderlink-investment-service` | Investments | **6007** | http://localhost:6007/swagger-ui.html |
| `founderlink-team-service` | Teams | **6008** | http://localhost:6008/swagger-ui.html |
| `founderlink-messaging-service` | Messaging | **6009** | http://localhost:6009/swagger-ui.html |
| `founderlink-notification-service` | Notifications | **6010** | http://localhost:6010/swagger-ui.html |

---

## STEP 4 — Verify Infrastructure

### 4.1 Eureka — http://localhost:6002
✅ All 7 services show status `UP`:
`AUTH` · `USER` · `STARTUP` · `INVESTMENT` · `TEAM` · `MESSAGING` · `NOTIFICATION`

### 4.2 RabbitMQ — http://localhost:15672
- Login: `guest` / `guest`
- Go to **Queues** tab — expect 3 queues once services are up:

| Queue | Triggered by |
|-------|-------------|
| `startup.created.queue` | `POST /api/startups` |
| `investment.created.queue` | `POST /api/investments` |
| `team.member.added.queue` | `POST /api/teams/join` |

### 4.3 Zipkin — http://localhost:9411
Click **Run Query** → traces appear after hitting endpoints (especially investment → startup Feign call gives a 2-span trace).

### 4.4 Grafana — http://localhost:3000
- Login: `admin` / `admin`
- **Explore → Loki** → filter by `app = founderlink-startup-service` → Run query

### 4.5 SonarQube — http://localhost:9000
- Login: `admin` / `admin` (prompted to change on first login)
- Run `run-sonar.bat` from project root after `mvn verify`

---

## STEP 5 — Dummy Users (One Per Role)

> Register all 4 before starting service tests.

| # | Name | Email | Password | Role |
|---|------|-------|---------|------|
| 1 | Sumit Gupta | sumit.gupta@founderlink.com | Sumit@1234 | ROLE_FOUNDER |
| 2 | Rahul Mehta | rahul.mehta@founderlink.com | Rahul@5678 | ROLE_INVESTOR |
| 3 | Priya Sharma | priya.sharma@founderlink.com | Priya@9999 | ROLE_COFUNDER |
| 4 | Arjun Singh | arjun.singh@founderlink.com | Arjun@0000 | ROLE_ADMIN |

---

## STEP 6 — Auth Service (http://localhost:6004/swagger-ui.html)

### ✅ 6.1 Register FOUNDER
`POST /api/auth/register`
```json
{
  "fullName": "Sumit Gupta",
  "email": "sumit.gupta@founderlink.com",
  "password": "Sumit@1234",
  "role": "ROLE_FOUNDER"
}
```
**Expected: 201** — copy the `token` (call it `TOKEN_SUMIT`)

### ✅ 6.2 Register INVESTOR
`POST /api/auth/register`
```json
{
  "fullName": "Rahul Mehta",
  "email": "rahul.mehta@founderlink.com",
  "password": "Rahul@5678",
  "role": "ROLE_INVESTOR"
}
```
**Expected: 201** — copy the `token` (call it `TOKEN_RAHUL`)

### ✅ 6.3 Register COFUNDER
`POST /api/auth/register`
```json
{
  "fullName": "Priya Sharma",
  "email": "priya.sharma@founderlink.com",
  "password": "Priya@9999",
  "role": "ROLE_COFUNDER"
}
```
**Expected: 201** — copy the `token` (call it `TOKEN_PRIYA`)

### ✅ 6.4 Register ADMIN
`POST /api/auth/register`
```json
{
  "fullName": "Arjun Singh",
  "email": "arjun.singh@founderlink.com",
  "password": "Arjun@0000",
  "role": "ROLE_ADMIN"
}
```
**Expected: 201** — copy the `token` (call it `TOKEN_ARJUN`)

### ✅ 6.5 Login (refresh token anytime)
`POST /api/auth/login`
```json
{
  "email": "sumit.gupta@founderlink.com",
  "password": "Sumit@1234"
}
```

### ❌ 6.6 Negative — Duplicate Email
`POST /api/auth/register` — use same email as Sumit again
```json
{
  "fullName": "Fake Sumit",
  "email": "sumit.gupta@founderlink.com",
  "password": "anything",
  "role": "ROLE_FOUNDER"
}
```
**Expected: 400** — `"Email already registered"`

### ❌ 6.7 Negative — Wrong Password
`POST /api/auth/login`
```json
{
  "email": "sumit.gupta@founderlink.com",
  "password": "wrongpassword"
}
```
**Expected: 400/500** — `"Invalid email or password"`

### ❌ 6.8 Negative — Non-existent Email
`POST /api/auth/login`
```json
{
  "email": "ghost@founderlink.com",
  "password": "Sumit@1234"
}
```
**Expected: 400/500** — `"Invalid email or password"`

---

## STEP 7 — User Service (http://localhost:6005/swagger-ui.html)

> Authorize with `TOKEN_SUMIT`

### ✅ 7.1 Create Profile for Sumit
`POST /api/users`
```json
{
  "fullName": "Sumit Gupta",
  "email": "sumit.gupta@founderlink.com",
  "role": "ROLE_FOUNDER",
  "phone": "+91-9876543210",
  "city": "Bengaluru",
  "bio": "Serial entrepreneur with 10 years in EdTech and SaaS",
  "skills": "Product Management, Fundraising, Go-to-Market",
  "linkedinUrl": "https://linkedin.com/in/sumitgupta"
}
```
**Expected: 201**

### ✅ 7.2 Create Profile for Rahul
Re-authorize with `TOKEN_RAHUL`, then:
`POST /api/users`
```json
{
  "fullName": "Rahul Mehta",
  "email": "rahul.mehta@founderlink.com",
  "role": "ROLE_INVESTOR",
  "phone": "+91-9988776655",
  "city": "Mumbai",
  "bio": "Angel investor with focus on EdTech and FinTech startups",
  "skills": "Due Diligence, Valuation, Portfolio Management",
  "linkedinUrl": "https://linkedin.com/in/rahulmehta"
}
```
**Expected: 201**

### ✅ 7.3 Get All Profiles
`GET /api/users`

### ✅ 7.4 Get Profile by Email
`GET /api/users/email/sumit.gupta@founderlink.com`

### ❌ 7.5 Negative — Non-ADMIN Tries to Delete a Profile
Authorize with `TOKEN_RAHUL` (INVESTOR), then:
`DELETE /api/users/1`
**Expected: 403 Forbidden** — only `ROLE_ADMIN` can delete profiles

### ✅ 7.6 Admin Deletes a Profile (clean-up test)
Re-authorize with `TOKEN_ARJUN` (ADMIN), then:
`DELETE /api/users/2`
**Expected: 200** — profile deleted

---

## STEP 8 — Startup Service (http://localhost:6006/swagger-ui.html)

> Authorize with `TOKEN_SUMIT` (FOUNDER)

### ✅ 8.1 Create Startup
`POST /api/startups`
```json
{
  "startupName": "EduVerse",
  "industry": "EdTech",
  "fundingStage": "MVP",
  "description": "AI-powered personalized learning platform for K-12 students across India",
  "founderEmail": "sumit.gupta@founderlink.com",
  "fundingGoal": 5000000.00,
  "location": "Bengaluru, India"
}
```
**Expected: 201** — note the `id` (should be `1`)
> ⚡ Fires `StartupCreatedEvent` → RabbitMQ → Notification for Sumit

### ✅ 8.2 Get All Startups
`GET /api/startups` — **Expected: 200 array with EduVerse**

### ✅ 8.3 Get by Founder Email
`GET /api/startups/founder/sumit.gupta@founderlink.com`

### ✅ 8.4 Get by Industry
`GET /api/startups/industry/EdTech`

### ✅ 8.5 Get by Funding Stage
`GET /api/startups/stage/MVP`

Valid values: `IDEA` · `MVP` · `EARLY_TRACTION` · `SCALING`

### ✅ 8.6 Get by Startup Name
`GET /api/startups/name/EduVerse`

### ✅ 8.7 Update Startup (FOUNDER only)
`PUT /api/startups/1`
```json
{
  "startupName": "EduVerse",
  "industry": "EdTech",
  "fundingStage": "EARLY_TRACTION",
  "description": "AI-powered personalized learning platform — now expanding to South-East Asia",
  "founderEmail": "sumit.gupta@founderlink.com",
  "fundingGoal": 15000000.00,
  "location": "Bengaluru, India"
}
```
**Expected: 200 — fundingStage updated to EARLY_TRACTION**

### ❌ 8.8 Negative — Investor Tries to Create a Startup
Re-authorize with `TOKEN_RAHUL` (INVESTOR), then:
`POST /api/startups`
```json
{
  "startupName": "FakeStartup",
  "industry": "FinTech",
  "fundingStage": "PRE_SEED",
  "description": "Should not be allowed",
  "founderEmail": "rahul.mehta@founderlink.com",
  "fundingGoal": 1000000.00,
  "location": "Mumbai"
}
```
**Expected: 403 Forbidden** — only `ROLE_FOUNDER` can create startups

### ❌ 8.9 Negative — Investor Tries to Delete a Startup
`DELETE /api/startups/1` (with RAHUL's token)
**Expected: 403 Forbidden**

### ❌ 8.10 Negative — Get Non-existent Startup
`GET /api/startups/999`
**Expected: 500** — `"Startup not found: 999"`

---

## STEP 9 — Investment Service (http://localhost:6007/swagger-ui.html)

> Authorize with `TOKEN_RAHUL` (INVESTOR)

### ✅ 9.1 Create Investment Offer
`POST /api/investments`
```json
{
  "investorName": "Rahul Mehta",
  "investorEmail": "rahul.mehta@founderlink.com",
  "startupName": "EduVerse",
  "founderEmail": "sumit.gupta@founderlink.com",
  "amountOffered": 1500000.00,
  "notes": "Looking for 8% equity in exchange for strategic investment and board participation."
}
```
**Expected: 201, `status: PENDING`**
> ⚡ Fires `InvestmentCreatedEvent` → Notification for Sumit

### ✅ 9.2 Get All Investments
`GET /api/investments`

### ✅ 9.3 Get by Investor Email
`GET /api/investments/investor/rahul.mehta@founderlink.com`

### ✅ 9.4 Get by Status
`GET /api/investments/status/PENDING`

### ✅ 9.5 Approve Investment *(switch to TOKEN_SUMIT — FOUNDER)*
`PUT /api/investments/1/approve`
**Expected: 200, `status: APPROVED`**

### ✅ 9.6 Complete Investment *(switch to TOKEN_ARJUN — ADMIN)*
`PUT /api/investments/1/complete`
**Expected: 200, `status: COMPLETED`**

### ❌ 9.7 Negative — Founder Tries to Create an Investment
Re-authorize with `TOKEN_SUMIT` (FOUNDER), then:
`POST /api/investments`
```json
{
  "investorName": "Sumit Gupta",
  "investorEmail": "sumit.gupta@founderlink.com",
  "startupName": "EduVerse",
  "founderEmail": "sumit.gupta@founderlink.com",
  "amountOffered": 500000.00,
  "notes": "Self-investing — should be blocked"
}
```
**Expected: 403 Forbidden** — only `ROLE_INVESTOR` can submit offers

### ❌ 9.8 Negative — Wrong Founder Email (mismatched ownership)
Re-authorize with `TOKEN_RAHUL`, then:
`POST /api/investments`
```json
{
  "investorName": "Rahul Mehta",
  "investorEmail": "rahul.mehta@founderlink.com",
  "startupName": "EduVerse",
  "founderEmail": "wrong.founder@founderlink.com",
  "amountOffered": 500000.00,
  "notes": "Wrong founder email — should fail"
}
```
**Expected: 500** — `"Founder email does not match the startup owner"`

### ❌ 9.9 Negative — Invest in a Non-existent Startup
`POST /api/investments`
```json
{
  "investorName": "Rahul Mehta",
  "investorEmail": "rahul.mehta@founderlink.com",
  "startupName": "GhostStartup",
  "founderEmail": "sumit.gupta@founderlink.com",
  "amountOffered": 100000.00,
  "notes": "Startup does not exist"
}
```
**Expected: 500** — `"Startup not found: GhostStartup"`

### ❌ 9.10 Negative — Non-Admin Tries to Delete an Investment
Authorize with `TOKEN_SUMIT` (FOUNDER):
`DELETE /api/investments/1`
**Expected: 403 Forbidden** — only `ROLE_ADMIN` can delete investments

### ❌ 9.11 Negative — Non-Admin Tries to Complete an Investment
Authorize with `TOKEN_RAHUL` (INVESTOR):
`PUT /api/investments/1/complete`
**Expected: 403 Forbidden** — only `ROLE_ADMIN` can mark as complete

---

## STEP 10 — Team Service (http://localhost:6008/swagger-ui.html)

> Authorize with `TOKEN_SUMIT` (FOUNDER)

### ✅ 10.1 Invite Priya as CTO
`POST /api/teams/invite`
```json
{
  "memberEmail": "priya.sharma@founderlink.com",
  "startupName": "EduVerse",
  "role": "CTO"
}
```
**Expected: 201, `status: PENDING`**

### ✅ 10.2 Get Invitations for Priya
`GET /api/teams/invitations/member/priya.sharma@founderlink.com`

### ✅ 10.3 Priya Accepts (COFUNDER joins)
Re-authorize with `TOKEN_PRIYA`, then:

> First get the `invitationId` from step 10.2's response.

`POST /api/teams/join`
```json
{
  "invitationId": 1,
  "memberEmail": "priya.sharma@founderlink.com",
  "memberName": "Priya Sharma",
  "experience": "5 years in distributed systems and ML infrastructure",
  "skills": "Java, Python, Kubernetes, TensorFlow"
}
```
**Expected: 201**
> ⚡ Fires `TeamMemberAddedEvent` → Notification for Priya: "You have joined EduVerse as CTO"

### ✅ 10.4 Get All Members of EduVerse
`GET /api/teams/startup/EduVerse`

### ✅ 10.5 Get Member by Email
`GET /api/teams/email/priya.sharma@founderlink.com`

### ✅ 10.6 Get Members by Role
`GET /api/teams/role/CTO`

### ❌ 10.7 Negative — Investor Tries to Invite a Member
Re-authorize with `TOKEN_RAHUL` (INVESTOR):
`POST /api/teams/invite`
```json
{
  "memberEmail": "someone@founderlink.com",
  "startupName": "EduVerse",
  "role": "CFO"
}
```
**Expected: 403 Forbidden** — only `ROLE_FOUNDER` can invite

### ❌ 10.8 Negative — Founder Tries to Join as COFUNDER
Re-authorize with `TOKEN_SUMIT` (FOUNDER):
`POST /api/teams/join`
```json
{
  "memberEmail": "sumit.gupta@founderlink.com",
  "startupName": "EduVerse"
}
```
**Expected: 403 Forbidden** — only `ROLE_COFUNDER` can join

### ❌ 10.9 Negative — Non-Founder, Non-Admin Tries to Remove a Member
Re-authorize with `TOKEN_RAHUL` (INVESTOR):
`DELETE /api/teams/1`
**Expected: 403 Forbidden** — only `ROLE_FOUNDER` or `ROLE_ADMIN` can remove members

---

## STEP 11 — Messaging Service (http://localhost:6009/swagger-ui.html)

> Authorize with `TOKEN_RAHUL` (INVESTOR)

### ✅ 11.1 Investor Sends Message to Founder
`POST /api/messages`
```json
{
  "senderEmail": "rahul.mehta@founderlink.com",
  "receiverEmail": "sumit.gupta@founderlink.com",
  "subject": "Investment Term Sheet Discussion",
  "content": "Hi Sumit! Excited about EduVerse. Can we schedule a call to discuss the term sheet?"
}
```
**Expected: 201**

### ✅ 11.2 Founder Replies
Re-authorize with `TOKEN_SUMIT`:
`POST /api/messages`
```json
{
  "senderEmail": "sumit.gupta@founderlink.com",
  "receiverEmail": "rahul.mehta@founderlink.com",
  "subject": "Re: Investment Term Sheet Discussion",
  "content": "Hi Rahul! Absolutely, let's connect this Friday at 3 PM IST."
}
```

### ✅ 11.3 CoFounder Sends Message
Re-authorize with `TOKEN_PRIYA`:
`POST /api/messages`
```json
{
  "senderEmail": "priya.sharma@founderlink.com",
  "receiverEmail": "sumit.gupta@founderlink.com",
  "subject": "ML Pipeline Demo Ready",
  "content": "Sumit, the new ML pipeline is ready for demo — shall we show it to Rahul on Friday?"
}
```

### ✅ 11.4 Get Full Conversation
`GET /api/messages/conversation?senderEmail=rahul.mehta@founderlink.com&receiverEmail=sumit.gupta@founderlink.com`

### ✅ 11.5 Get All Messages by Sender
`GET /api/messages/sender/rahul.mehta@founderlink.com`

### ❌ 11.6 Negative — Non-Admin Tries to Delete a Message
Re-authorize with `TOKEN_SUMIT` (FOUNDER):
`DELETE /api/messages/1`
**Expected: 403 Forbidden** — only `ROLE_ADMIN` can delete messages

### ✅ 11.7 Admin Deletes a Message
Re-authorize with `TOKEN_ARJUN` (ADMIN):
`DELETE /api/messages/1`
**Expected: 200** — deleted

---

## STEP 12 — Notification Service (http://localhost:6010/swagger-ui.html)

> Authorize with `TOKEN_SUMIT`

### ✅ 12.1 Get Sumit's Notifications
`GET /api/notifications/user/sumit.gupta@founderlink.com`

**Expect 2+ notifications:**
| # | Title | Type | Trigger |
|---|-------|------|---------|
| 1 | Startup Created | STARTUP | EduVerse was registered |
| 2 | New Investment Offer | INVESTMENT | Rahul offered $1.5M |

### ✅ 12.2 Get Priya's Notifications
Re-authorize with `TOKEN_PRIYA`:
`GET /api/notifications/user/priya.sharma@founderlink.com`

**Expect 1 notification:**
| # | Title | Type | Trigger |
|---|-------|------|---------|
| 1 | Team Invitation Accepted | TEAM | Priya joined EduVerse as CTO |

### ✅ 12.3 Get Unread Notifications for Sumit
`GET /api/notifications/user/sumit.gupta@founderlink.com/unread`

### ✅ 12.4 Mark Notification as Read
`PUT /api/notifications/1/read`
**Expected: 200, `isRead: true`**

### ✅ 12.5 Re-check Unread (should now be 1 fewer)
`GET /api/notifications/user/sumit.gupta@founderlink.com/unread`

### ❌ 12.6 Negative — Non-Admin Tries to Get All Notifications (Admin only)
Re-authorize with `TOKEN_SUMIT` (FOUNDER):
`GET /api/notifications`
**Expected: 403 Forbidden** — only `ROLE_ADMIN`

### ❌ 12.7 Negative — Non-Admin Tries to Get by Type
`GET /api/notifications/type/STARTUP` (with SUMIT's token)
**Expected: 403 Forbidden**

### ✅ 12.8 Admin Views All Notifications
Re-authorize with `TOKEN_ARJUN` (ADMIN):
`GET /api/notifications`
**Expected: 200 — all notifications from all users**

### ❌ 12.9 Negative — Non-Admin Tries to Delete a Notification
Re-authorize with `TOKEN_RAHUL` (INVESTOR):
`DELETE /api/notifications/1`
**Expected: 403 Forbidden**

### ✅ 12.10 Admin Deletes a Notification
Re-authorize with `TOKEN_ARJUN` (ADMIN):
`DELETE /api/notifications/1`
**Expected: 200**

---

## STEP 13 — Verify Zipkin Traces (http://localhost:9411)

1. **Service** = `founderlink-investment-service` → Run Query
2. Click the `POST /api/investments` trace
3. Verify **2 spans**: `investment-service` + `startup-service` (Feign call)
4. Try **Service** = `founderlink-api-gateway` → see all intercepted requests

---

## Quick Reference — Who Can Do What

| Action | FOUNDER | INVESTOR | COFUNDER | ADMIN |
|--------|---------|---------|---------|-------|
| Register / Login | ✅ | ✅ | ✅ | ✅ |
| Create Startup | ✅ | ❌ | ❌ | ❌ |
| Update / Delete Startup | ✅ | ❌ | ❌ | ❌ |
| Submit Investment Offer | ❌ | ✅ | ❌ | ❌ |
| Approve / Reject Investment | ✅ | ❌ | ❌ | ❌ |
| Complete / Delete Investment | ❌ | ❌ | ❌ | ✅ |
| Invite Team Member | ✅ | ❌ | ❌ | ❌ |
| Join Startup as CoFounder | ❌ | ❌ | ✅ | ❌ |
| Remove Team Member | ✅ | ❌ | ❌ | ✅ |
| Send Message | ✅ | ✅ | ✅ | ❌ |
| Delete Message | ❌ | ❌ | ❌ | ✅ |
| Delete User Profile | ❌ | ❌ | ❌ | ✅ |
| Get All Notifications | ❌ | ❌ | ❌ | ✅ |
| Delete Notification | ❌ | ❌ | ❌ | ✅ |
| Read Own Notifications | ✅ | ✅ | ✅ | ✅ |

---

## Dummy Data Summary

| User | Email | Password | Role | Token Alias |
|------|-------|---------|------|-------------|
| Sumit Gupta | sumit.gupta@founderlink.com | Sumit@1234 | ROLE_FOUNDER | TOKEN_SUMIT |
| Rahul Mehta | rahul.mehta@founderlink.com | Rahul@5678 | ROLE_INVESTOR | TOKEN_RAHUL |
| Priya Sharma | priya.sharma@founderlink.com | Priya@9999 | ROLE_COFUNDER | TOKEN_PRIYA |
| Arjun Singh | arjun.singh@founderlink.com | Arjun@0000 | ROLE_ADMIN | TOKEN_ARJUN |

| Entity | Key Data |
|--------|---------|
| Startup | Name: **EduVerse**, Industry: EdTech, Stage: MVP → EARLY_TRACTION, Goal: $5M → $15M |
| Investment | Investor: Rahul, Amount: $1.5M, Flow: PENDING → APPROVED → COMPLETED |
| Team | Member: Priya, Role: CTO, Startup: EduVerse |


## STEP 14 — Stopping the Stack

```cmd
REM Stop all containers (keep data)
docker-compose stop

REM Stop and remove containers (keep volumes/data)
docker-compose down

REM Full reset — removes ALL data
docker-compose down -v
