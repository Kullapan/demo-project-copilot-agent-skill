# Copilot Agent Skill Demo Project (Java Maven)

This repository contains a simple Java Maven project designed specifically to showcase the capabilities of GitHub Copilot Agent skills.

---

## 🛠️ Project Structure
The project uses a standard multi-layered architecture:
- **Controller ([UserController.java](src/main/java/com/demo/copilot/controller/UserController.java))**: Handles incoming HTTP REST requests for registering and updating users.
- **Service ([UserService.java](src/main/java/com/demo/copilot/service/UserService.java))**: Enforces validation logic (e.g., age checks, email duplication check) and coordinates persistence and welcome notifications.
- **Repository ([UserRepository.java](src/main/java/com/demo/copilot/repository/UserRepository.java))**: Simulates memory-based user storage and deliberately contains security flaws for demo targeting.
- **Model ([User.java](src/main/java/com/demo/copilot/model/User.java))**: Standard User entity class.

---

## 📥 Installing Agent Skills (Using GitHub CLI)
To demonstrate the custom skills used in this workspace, you can install them directly into this repository using the GitHub CLI (`gh` v2.90.0+):

```bash
# 1. Install 'acquire-codebase-knowledge' skill to workspace scope
gh skill install github/awesome-copilot acquire-codebase-knowledge --scope workspace

# 2. Install 'security-review' skill to workspace scope
gh skill install github/awesome-copilot security-review --scope workspace
```

These commands will pull the skills and place them under your `.agents/skills/` directory, allowing customization-aware agents to utilize them for code analysis.

---

## 🚀 How to Build and Compile
Make sure you have JDK 17+ and Maven installed. Run the following command in the root directory to verify everything compiles:
```bash
mvn clean compile
```

---

## 🎯 Copilot Agent Demo Scenarios & Expected Results

### Scenario 1: Tracing Workflows & Business Logic (`acquire-codebase-knowledge`)
Demonstrate how the agent traces operations across multiple files and maps out all application flows and use cases.

* **Example Prompt:**
  > `@workspace Scan the repository, discover all use cases and end-to-end data flows present in the codebase, and document them. Explain the business rules, validations, and integrations for each flow. Use the acquire-codebase-knowledge skill to generate the documentation.`
* **Expected Result:**
  1. The agent executes `scan.py` (which it finds in `.agents/skills/acquire-codebase-knowledge/scripts/scan.py`).
  2. The agent generates **7 markdown files** under `docs/codebase/`:
     - `STACK.md`: Lists Java 17, Spring Boot, and Maven dependencies.
     - `STRUCTURE.md`: Outlines the multi-layered project structure.
     - `ARCHITECTURE.md`: Illustrates the flow from Controller ➡️ Service ➡️ Repository.
     - `CONVENTIONS.md`: Documents naming conventions (e.g., package structure, DTO models).
     - `INTEGRATIONS.md`: Documents the simulated SMTP server setup in the welcome email workflow.
     - `TESTING.md`: Identifies testing framework configurations.
     - `CONCERNS.md`: Highlights the use of insecure MD5 hashing and hardcoded secret keys.
  3. The agent returns a comprehensive summary of the project architecture and answers any of your custom questions.

### Scenario 2: Detecting Vulnerabilities (`security-review`)
Demonstrate how the agent identifies critical security flaws in the code and suggests appropriate remediations.

* **Example Prompt:**
  > `@workspace Run a security review on this repository using the security-review skill and suggest fixes for any high-risk vulnerabilities.`
* **Expected Result:**
  The agent returns a structured markdown report containing:
  1. **Findings Summary Table:**
     - 🔴 **CRITICAL**: 1 (SQL Injection in `UserRepository.java`)
     - 🟠 **HIGH**: 2 (Hardcoded Key and Weak Cryptography MD5 in `UserRepository.java`)
  2. **Detailed Finding Breakdown:**
     - **SQL Injection**: Points out line numbers in `UserRepository.findByUsername` where `Statement.executeQuery` runs a raw string concatenation: `"SELECT ... WHERE username = '" + username + "'"`.
     - **Weak Hashing**: Flags the usage of `MessageDigest.getInstance("MD5")` inside `hashPassword` and explains why MD5 is unsafe.
     - **Hardcoded Secret**: Identifies `private static final String ENCRYPTION_KEY = "..."` and warns about secret exposure.
  3. **Proposed Patches:** Provides code diffs replacing raw SQL queries with `PreparedStatement`, MD5 with a secure algorithm (like SHA-256 or BCrypt), and recommending loading the secret key from environment variables.
