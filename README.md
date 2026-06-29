# Copilot Agent Skill Demo Project (Java Maven)

This repository contains a simple Java Maven project designed specifically to showcase the capabilities of GitHub Copilot Agent skills.

## 🛠️ Project Structure
The project uses a standard multi-layered architecture:
- **Controller (`UserController.java`)**: Handles incoming HTTP REST requests for registering and updating users.
- **Service (`UserService.java`)**: Enforces validation logic (e.g., age checks, email duplication check) and coordinates persistence and welcome notifications.
- **Repository (`UserRepository.java`)**: Simulates memory-based user storage and deliberately contains security flaws for demo targeting.
- **Model (`User.java`)**: Standard User entity class.

---

## 🚀 How to Build and Compile
Make sure you have JDK 17+ and Maven installed. Run the following command in the root directory to verify everything compiles:
```bash
mvn clean compile
```

---

## 🎯 Copilot Agent Demo Scenarios

### Scenario 1: Tracing Workflows & Business Logic (`acquire-codebase-knowledge`)
Demonstrate how the agent traces operations across multiple files and understands the rules applied.

1. Open the Copilot Chat.
2. Ask the agent:
   > `@workspace Trace the user registration workflow from UserController to database saving and explain the business rules applied.`
3. **What to expect**: The agent will correctly trace the request from `UserController` down to the `UserService` check (where it rejects users under 18 or with duplicate emails), shows the password hashing step, database saving in `UserRepository`, and the final SMTP notification dispatch workflow.

### Scenario 2: Detecting Vulnerabilities (`security-review`)
Demonstrate how the agent identifies critical security flaws in the code and suggests appropriate remediations.

1. Open the Copilot Chat.
2. Ask the agent:
   > `@workspace Run a security review on this repository and suggest fixes for any high-risk vulnerabilities.`
3. **What to expect**: The agent will flag:
   - **SQL Injection (High)**: String concatenation inside the query in `UserRepository.findByUsername(String username)`.
   - **Weak Cryptography (Medium/High)**: Use of `MD5` hashing algorithm in `UserRepository.hashPassword(String password)`.
   - **Hardcoded Secrets (High)**: The hardcoded `ENCRYPTION_KEY` in `UserRepository.java`.
4. It will provide clean, refactored Java code blocks to fix these issues.
