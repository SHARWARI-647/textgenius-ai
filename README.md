
# TextGenius AI 🤖

### Your Intelligent AI-Powered Text Assistant

TextGenius AI is a full-stack AI-powered text processing application built using Java, Spring Boot, Spring AI, and Ollama. It helps users understand and interact with text through AI-powered summarization, explanation, key point extraction, title generation, and conversational chat.

---

## 🚀 Features

- **Text Summarization:** Generate concise summaries of lengthy text.
- **Text Explanation:** Understand complex topics in simple language.
- **Key Points Extraction:** Extract important information from text.
- **Title Generation:** Automatically generate meaningful titles.
- **AI Chat:** Ask questions about the provided text and receive AI-generated answers.
- **Conversation History:** Save and access previous conversations.
- **Dynamic Chat Sessions:** Create multiple independent chat sessions.
- **Delete Conversations:** Delete unwanted chat history.
- **Database Integration:** Store chat conversations in MySQL.
- **Responsive UI:** User-friendly interface for desktop and mobile devices.

---

## 🛠️ Technologies Used

### Backend
- Java 17
- Spring Boot
- Spring AI
- Spring Web
- Spring Data JPA
- Hibernate

### AI Integration
- Ollama
- Llama 3.2

### Frontend
- HTML5
- CSS3
- JavaScript
- Thymeleaf

### Database
- MySQL

### API Testing
- Postman

### Development Tools
- IntelliJ IDEA
- Maven
- Git and GitHub

---

## 📂 Project Structure

```text
TextGenius-AI/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/ai_text_assistant/
│       │       ├── controller/
│       │       ├── service/
│       │       ├── repository/
│       │       ├── entity/
│       │       ├── dto/
│       │       └── AiTextAssistantApplication.java
│       │
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   │   └── style.css
│           │   └── js/
│           │       └── script.js
│           │
│           ├── templates/
│           │   └── index.html
│           │
│           └── application.properties
│
├── pom.xml
└── README.md
```

---

## ⚙️ Prerequisites

Before running this project, make sure you have installed:

- Java 17 or higher
- IntelliJ IDEA
- Maven
- MySQL Server
- Ollama
- Postman (optional, for API testing)

---

## 🔧 Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/textgenius-ai.git
```

Navigate to the project directory:

```bash
cd textgenius-ai
```

### 2. Create the MySQL Database

Open phpMyAdmin or your MySQL client and execute:

```sql
CREATE DATABASE ai_text_assistant;
```

### 3. Configure MySQL

Open:

`src/main/resources/application.properties`

Configure your database connection:

```properties
spring.application.name=textgenius-ai

server.port=8080

spring.ai.ollama.base-url=http://localhost:11434

spring.ai.ollama.chat.options.model=llama3.2

spring.datasource.url=jdbc:mysql://localhost:3306/ai_text_assistant
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Note:** Update the MySQL username and password according to your local configuration.

### 4. Install Ollama and Download the AI Model

Download Ollama:

https://ollama.com/

Pull the Llama 3.2 model:

```bash
ollama pull llama3.2
```

Verify the model:

```bash
ollama list
```

Make sure Ollama is running before starting the Spring Boot application.

### 5. Run the Application

Open the project in IntelliJ IDEA.

Run:

`AiTextAssistantApplication.java`

Alternatively, use Maven:

```bash
mvn spring-boot:run
```

### 6. Open the Application

Open your browser and visit:

```text
http://localhost:8080/
```

---

## 🔗 REST API Endpoints

### 1. Process Text

**Endpoint:**

```http
POST /api/text/process
```

**Request Body:**

```json
{
    "text": "Spring Boot is a Java framework used to build applications.",
    "action": "SUMMARIZE"
}
```

**Supported Actions:**

| Action | Description |
|---|---|
| SUMMARIZE | Summarizes the text |
| EXPLAIN | Explains the text |
| KEY_POINTS | Extracts important points |
| GENERATE_TITLE | Generates a suitable title |

### 2. Chat with Text

**Endpoint:**

```http
POST /api/text/chat
```

**Request Body:**

```json
{
    "sessionId": "session-101",
    "text": "Spring Boot is a Java framework.",
    "question": "What is Spring Boot?"
}
```

### 3. Get Chat History

**Endpoint:**

```http
GET /api/chat-history/{sessionId}
```

### 4. Get All Chat Sessions

**Endpoint:**

```http
GET /api/chat-history/sessions
```

### 5. Delete Chat History

**Endpoint:**

```http
DELETE /api/chat-history/{sessionId}
```

---

## 🖥️ Application Modules

| Module | Functionality |
|---|---|
| Text Processing | Summarize, explain and analyze text |
| Title Generator | Generate titles using AI |
| AI Chat | Ask questions about entered text |
| Chat History | View previous conversations |
| Session Management | Create and delete chat sessions |
| Database | Persist conversation history |

---

## 🔮 Future Enhancements

- PDF and DOCX file upload.
- Document-based question answering.
- User authentication and authorization.
- Export AI-generated summaries.
- Support for multiple AI models.
- Dark mode.
- Conversation search functionality.

---

## 👨‍💻 Author

**Your Name**
Sharwari Ajay Rahangdale
Java Full Stack Developer

---

## 📜 License

This project is developed for educational and learning purposes.
