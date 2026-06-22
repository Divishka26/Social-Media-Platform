# Pulse — Social Media Platform

A full-stack social networking application built with **Spring Boot** (REST API) and **React** (frontend).

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Security, JWT |
| Database | H2 (default, zero-setup) / MySQL (optional) |
| Frontend | React 18, React Router v6, Axios, Vite |
| Auth | JWT (jjwt 0.11.5) stored in localStorage |

---

## Project Structure

```
social-media-platform/
├── backend/                          ← Spring Boot Maven project
│   ├── pom.xml
│   └── src/main/java/com/socialmedia/
│       ├── SocialMediaApplication.java
│       ├── config/        (SecurityConfig, DataSeeder)
│       ├── controller/    (Auth, User, Post, Comment, Like, Follow, Feed, Activity)
│       ├── dto/           (all request/response DTOs)
│       ├── exception/     (custom exceptions + global handler)
│       ├── model/         (JPA entities: User, Post, Comment, Like, Follow, ActivityFeed)
│       ├── repository/    (Spring Data interfaces)
│       ├── security/      (JwtUtil, JwtAuthFilter, UserDetailsServiceImpl, SecurityUtils)
│       └── service/       (business logic per domain)
│
└── social-frontend/                  ← React + Vite project
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── api/           (axios.js — JWT interceptor)
        ├── context/       (AuthContext.jsx)
        ├── components/    (Navbar, PostCard, CommentBox, FollowButton)
        └── pages/         (LoginPage, FeedPage, PostPage, ProfilePage, ActivityPage)
```

---

## Running the App — Step by Step

### Prerequisites
- **Java 17+** (Java 21 is fine)
- **Node.js 18+** and npm
- **IntelliJ IDEA** (Community or Ultimate)

---

### Step 1 — Open the backend in IntelliJ

1. Open IntelliJ → **File → Open** → select the `backend/` folder  
   (IntelliJ detects the `pom.xml` and imports it as a Maven project automatically)

2. Wait for Maven to download all dependencies (~2 min on first run).

3. Run the app:  
   - Open `SocialMediaApplication.java`  
   - Click the green ▶ **Run** button in the gutter  
   - OR right-click → **Run 'SocialMediaApplication'**

4. The backend starts on **http://localhost:8080**

> **H2 console** (browse the database in-browser):  
> http://localhost:8080/h2-console  
> JDBC URL: `jdbc:h2:mem:socialmediadb` | User: `sa` | Password: *(leave blank)*

---

### Step 2 — Start the React frontend

Open a terminal in the `social-frontend/` folder:

```bash
npm install
npm run dev
```

The frontend starts at **http://localhost:5173**

---

### Step 3 — Log in and explore

Three demo accounts are seeded automatically with posts, follows and activity:

| Email | Password |
|---|---|
| alice@example.com | password123 |
| bob@example.com | password123 |
| carol@example.com | password123 |

---

## Optional: Switch to MySQL

1. Create the database:
   ```sql
   CREATE DATABASE social_media_db;
   ```

2. Edit `backend/src/main/resources/application-mysql.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. In IntelliJ Run Configuration → **Active profiles**: `mysql`  
   OR run via terminal:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

---

## API Reference

### Auth (public)
| Method | Endpoint | Body |
|---|---|---|
| POST | /api/auth/register | `{username, email, password}` |
| POST | /api/auth/login | `{email, password}` |

### Users (requires JWT)
| Method | Endpoint | Notes |
|---|---|---|
| GET | /api/users/profile | Current user's profile |
| GET | /api/users/{id} | Any user by ID |
| GET | /api/users/search?query= | Search by username |
| PUT | /api/users/{id} | Update own profile (bio, profilePicture) |
| DELETE | /api/users/{id} | Delete own account |

### Posts
| Method | Endpoint | Notes |
|---|---|---|
| POST | /api/posts | Create post |
| GET | /api/posts | All posts (newest first) |
| GET | /api/posts/{id} | Single post |
| GET | /api/posts/user/{userId} | Posts by user |
| PUT | /api/posts/{id} | Edit own post |
| DELETE | /api/posts/{id} | Delete own post |

### Feed
| Method | Endpoint | Notes |
|---|---|---|
| GET | /api/feed | Posts from self + followed users |

### Likes
| Method | Endpoint | Notes |
|---|---|---|
| POST | /api/likes/{postId} | Like a post |
| DELETE | /api/likes/{postId} | Unlike a post |
| GET | /api/likes/{postId} | Like count + liked status |

### Comments
| Method | Endpoint | Notes |
|---|---|---|
| POST | /api/comments | Add comment `{postId, content}` |
| GET | /api/comments/post/{postId} | Get comments for post |
| DELETE | /api/comments/{id} | Delete comment (owner or post owner) |

### Follows
| Method | Endpoint | Notes |
|---|---|---|
| POST | /api/follows/{userId} | Follow user |
| DELETE | /api/follows/{userId} | Unfollow user |
| GET | /api/follows/followers/{userId} | Get followers list |
| GET | /api/follows/following/{userId} | Get following list |

### Activity
| Method | Endpoint | Notes |
|---|---|---|
| GET | /api/activity | Notifications for current user |

---

## Architecture Notes

- **Layered MVC**: Controller → Service → Repository (strict one-way dependency)
- **DTO Pattern**: Entities never leave the service layer; controllers receive/return DTOs only
- **Social Graph Model**: Follow is a self-referential many-to-many (User→User) via a join entity
- **RESTful API**: Resource-oriented URLs, correct HTTP verbs, meaningful status codes
- **JWT Stateless Auth**: No sessions; every request carries a signed bearer token
- **@Transactional on all Services**: Keeps the Hibernate session open during lazy-association traversal

---

## Troubleshooting

| Problem | Fix |
|---|---|
| CORS error in browser | Make sure the backend is running on port 8080 and frontend on 5173 |
| H2 console shows blank iframe | Already fixed in SecurityConfig (`frameOptions.sameOrigin`) |
| 401 on every request | JWT expired or missing — log out and log in again |
| Maven can't find jjwt | Run **Maven → Reload All Maven Projects** in IntelliJ |
| Port 8080 in use | Change `server.port` in application.properties |
