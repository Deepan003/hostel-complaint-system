<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0f2027,50:203a43,100:2c5364&height=220&section=header&text=Hostel%20Complaint%20System&fontSize=44&fontColor=ffffff&animation=fadeIn&fontAlignY=36&desc=Raise%20it.%20Track%20it.%20Fix%20it.&descAlignY=56&descSize=18" width="100%"/>

<a href="https://github.com/Deepan003/hostel-complaint-system">
<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&pause=1100&color=36BCF7&center=true&vCenter=true&width=640&lines=Students+raise+hostel+complaints+in+seconds;Wardens+track+every+issue+from+OPEN+to+RESOLVED;Java+17+%E2%80%A2+Spring+Boot+3+%E2%80%A2+Spring+Security+%E2%80%A2+MySQL" alt="Typing tagline"/>
</a>

<br/>

<img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
<img src="https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white"/>
<img src="https://img.shields.io/badge/Spring_Security-BCrypt-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white"/>
<img src="https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white"/>
<img src="https://img.shields.io/badge/JUnit_5-Mockito-25A162?style=for-the-badge&logo=junit5&logoColor=white"/>
<br/>
<img src="https://github.com/Deepan003/hostel-complaint-system/actions/workflows/ci.yml/badge.svg" alt="Build status"/>

</div>

---

## 💡 The problem

In most college hostels, a broken fan or dead Wi-Fi is reported by **telling someone in the corridor** or posting in a WhatsApp group. Complaints get lost, students don't know if anyone is working on it, and the warden has no overview.

**Hostel Complaint System** is a REST API that fixes this:

- 🧑‍🎓 **Students** register, raise complaints (Electrical, Plumbing, Internet, Mess…) and track their status.
- 🧑‍💼 **Wardens** see every complaint oldest-first, move it forward and leave notes like *"Electrician visiting tomorrow"*.
- 📊 A **dashboard endpoint** shows how many complaints are Open / In Progress / Resolved.

## 🔄 How a complaint moves

```mermaid
stateDiagram-v2
    direction LR
    [*] --> OPEN: student raises it
    OPEN --> IN_PROGRESS: warden picks it up
    OPEN --> RESOLVED: quick fix
    IN_PROGRESS --> RESOLVED: work done
    RESOLVED --> [*]
```

A complaint can only move **forward**. Trying to reopen a resolved complaint returns `400 Bad Request`. The rule lives in one place: `ComplaintStatus.canMoveTo()`.

## 🏗️ Architecture

```mermaid
flowchart LR
    C([Client<br/>Postman / curl / frontend]) -->|HTTP + Basic Auth| S[Spring Security<br/>who are you? what's your role?]
    S --> CT[Controllers<br/>JSON in / out]
    CT --> SV[Services<br/>business rules]
    SV --> R[Repositories<br/>Spring Data JPA]
    R --> DB[(H2 / MySQL)]
    CT -.errors.-> EH[GlobalExceptionHandler<br/>clean JSON errors]
```

| Layer | What it does | Files |
|---|---|---|
| **Controller** | Receives HTTP requests, validates JSON, returns responses | `web/` |
| **Service** | Business rules: status changes, who can see what | `service/` |
| **Repository** | Database access. Spring writes the SQL from method names | `repository/` |
| **Model** | Java classes mapped to tables with JPA | `model/` |
| **Security** | Login with BCrypt-hashed passwords, role-based access | `security/` |

## 🔌 API

| Method | Endpoint | Who | What |
|---|---|---|---|
| `POST` | `/api/auth/register` | Anyone | Register as a student |
| `POST` | `/api/complaints` | Student | Raise a complaint |
| `GET` | `/api/complaints/my` | Student | My complaints (newest first) |
| `GET` | `/api/complaints/{id}` | Owner / Warden | One complaint |
| `GET` | `/api/complaints?status=OPEN` | Warden | All complaints, optional filter |
| `PATCH` | `/api/complaints/{id}/status` | Warden | Move forward + add a note |
| `GET` | `/api/complaints/stats` | Warden | Count per status |

<details>
<summary><b>▶ Try it with curl</b></summary>

```bash
# 1. Register a student
curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Asha","email":"asha@test.com","password":"secret123","roomNumber":"B-204"}'

# 2. Raise a complaint (logged in as the student)
curl -X POST localhost:8080/api/complaints -u asha@test.com:secret123 -H "Content-Type: application/json" \
  -d '{"title":"Wi-Fi down","description":"No internet on 2nd floor","category":"INTERNET"}'

# 3. Warden lists open complaints
curl "localhost:8080/api/complaints?status=OPEN" -u warden@hostel.local:warden123

# 4. Warden updates the status
curl -X PATCH localhost:8080/api/complaints/1/status -u warden@hostel.local:warden123 \
  -H "Content-Type: application/json" -d '{"status":"IN_PROGRESS","note":"Router being replaced"}'

# 5. Dashboard counts
curl localhost:8080/api/complaints/stats -u warden@hostel.local:warden123
```
</details>

## 🚀 Run it

**Requirements:** Java 17+ and Maven (or just open the folder in IntelliJ IDEA).

```bash
mvn spring-boot:run          # starts on http://localhost:8080 with an in-memory database
mvn test                     # runs unit + API tests
```

**With MySQL** (data is kept after restart):

```bash
DB_USERNAME=root DB_PASSWORD=yourpass mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

A warden account is created on startup: `warden@hostel.local` / `warden123`. Change it in `application.properties`.

## 🧪 Tests

- **`ComplaintStatusTest`**: the status rules on their own (no Spring).
- **`ComplaintServiceTest`**: service logic with **Mockito** fake repositories.
- **`ComplaintApiTest`**: the whole app with **MockMvc**: register → raise → update → reject going backwards, plus 401/403 security checks.

Every push runs the tests on **GitHub Actions** (see the badge above).

## 🛣️ What's next

- [ ] JWT login instead of HTTP Basic
- [ ] Pagination for the warden's list
- [ ] Email the student when their complaint is resolved
- [ ] Simple React frontend

---

<div align="center">

📘 New to the code? Start with **[LEARN.md](LEARN.md)**: a file-by-file walkthrough.

<sub>Built by <a href="https://www.linkedin.com/in/deepan-pramanick-3b3b90285/">Deepan Pramanick</a> · B.Tech IT, IEM Kolkata</sub>

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:2c5364,50:203a43,100:0f2027&height=100&section=footer" width="100%"/>

</div>
