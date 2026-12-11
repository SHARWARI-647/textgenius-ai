
// ==========================================
// 1. SESSION MANAGEMENT
// ==========================================

function generateSessionId() {
    return crypto.randomUUID();
}

let currentSessionId =
    localStorage.getItem("currentSessionId") || generateSessionId();

localStorage.setItem("currentSessionId", currentSessionId);


// ==========================================
// 2. PROCESS TEXT
// ==========================================

async function processText(action) {

    const text = document.getElementById("inputText").value.trim();
    const resultDiv = document.getElementById("result");

    if (!text) {
        resultDiv.textContent = "Please enter some text first.";
        return;
    }

    resultDiv.innerHTML = `
        <div class="loading">
            <div class="spinner"></div>
            <p>AI is thinking... Please wait.</p>
        </div>
    `;

    try {

        const response = await fetch("/api/text/process", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                text: text,
                action: action
            })
        });

        if (!response.ok) {
            throw new Error("Text processing failed: " + response.status);
        }

        const data = await response.json();

        // Supports either a plain string or a JSON response object.
        const result = typeof data === "string"
            ? data
            : data.result ?? data.response ?? data.answer ?? "";

        resultDiv.textContent = result || "No result received from AI.";

    } catch (error) {

        console.error("Text processing error:", error);

        resultDiv.textContent =
            "Unable to process text. Please try again.";

    }
}


// ==========================================
// 3. SEND CHAT MESSAGE
// ==========================================

async function sendChatMessage() {

    const questionInput = document.getElementById("chatQuestion");
    const chatMessages = document.getElementById("chatMessages");
    const text = document.getElementById("inputText").value.trim();

    const question = questionInput.value.trim();

    if (!text) {
        alert("Please enter your text first.");
        return;
    }

    if (!question) {
        alert("Please enter a question.");
        return;
    }

    // Display user message
    const userMessage = document.createElement("div");
    userMessage.className = "chat-message user-message";
    userMessage.textContent = question;

    chatMessages.appendChild(userMessage);

    questionInput.value = "";

    // Display loading message
    const loadingMessage = document.createElement("div");
    loadingMessage.className = "chat-message ai-message";
    loadingMessage.textContent = "AI is thinking...";

    chatMessages.appendChild(loadingMessage);

    chatMessages.scrollTop = chatMessages.scrollHeight;

    try {

        const response = await fetch("/api/text/chat", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                sessionId: currentSessionId,
                text: text,
                question: question
            })
        });

        if (!response.ok) {
            throw new Error("Chat API failed: " + response.status);
        }

        const data = await response.json();

        loadingMessage.textContent =
            data.answer || "No answer received from AI.";

        // Refresh conversation list to show the new title.
        await loadSessions();

    } catch (error) {

        console.error("Chat error:", error);

        loadingMessage.textContent =
            "Unable to get AI response. Please try again.";

    }

    chatMessages.scrollTop = chatMessages.scrollHeight;
}


// ==========================================
// 4. CREATE NEW CHAT
// ==========================================

async function createNewChat() {

    currentSessionId = generateSessionId();

    localStorage.setItem("currentSessionId", currentSessionId);

    document.getElementById("chatMessages").innerHTML = `
        <p class="welcome-message">
            Hello! Ask me anything about your text.
        </p>
    `;

    document.getElementById("chatQuestion").value = "";

    await loadSessions();
}


// ==========================================
// 5. LOAD ALL PREVIOUS CONVERSATIONS
// ==========================================

async function loadSessions() {

    const sessionList = document.getElementById("sessionList");

    if (!sessionList) return;

    try {

        const response = await fetch("/api/chat-history/sessions");

        if (!response.ok) {
            throw new Error("Unable to load conversations");
        }

        const sessions = await response.json();

        sessionList.innerHTML = "";

        if (!sessions.length) {
            sessionList.textContent = "No previous conversations.";
            return;
        }

        sessions.forEach(session => {

            const item = document.createElement("div");
            item.className = "session-item";

            if (session.sessionId === currentSessionId) {
                item.classList.add("active");
            }

            // Conversation title
            const selectButton = document.createElement("button");

            selectButton.className = "session-select";

            selectButton.textContent =
                session.title || "Untitled Conversation";

            selectButton.onclick = () => {
                openConversation(session.sessionId);
            };

            // Delete button
            const deleteButton = document.createElement("button");

            deleteButton.className = "delete-session";
            deleteButton.textContent = "Delete";

            deleteButton.onclick = () => {
                deleteConversation(session.sessionId);
            };

            item.appendChild(selectButton);
            item.appendChild(deleteButton);

            sessionList.appendChild(item);

        });

    } catch (error) {

        console.error("Session loading error:", error);

        sessionList.textContent =
            "Unable to load previous conversations.";

    }
}


// ==========================================
// 6. OPEN PREVIOUS CONVERSATION
// ==========================================

async function openConversation(sessionId) {

    currentSessionId = sessionId;

    localStorage.setItem("currentSessionId", sessionId);

    await loadChatHistory(sessionId);

    await loadSessions();
}


// ==========================================
// 7. LOAD CHAT HISTORY
// ==========================================

async function loadChatHistory(sessionId) {

    const chatMessages = document.getElementById("chatMessages");

    try {

        const response = await fetch(
            `/api/chat-history/${encodeURIComponent(sessionId)}`
        );

        if (!response.ok) {
            throw new Error("Unable to load chat history");
        }

        const history = await response.json();

        chatMessages.innerHTML = "";

        if (!history.length) {

            chatMessages.innerHTML = `
                <p class="welcome-message">
                    Hello! Ask me anything about your text.
                </p>
            `;

            return;
        }

        // Restore original text if the history API provides it.
        if (history[0].text) {
            document.getElementById("inputText").value =
                history[0].text;
        }

        history.forEach(chat => {

            const userMessage = document.createElement("div");

            userMessage.className = "chat-message user-message";
            userMessage.textContent = chat.question;

            const aiMessage = document.createElement("div");

            aiMessage.className = "chat-message ai-message";
            aiMessage.textContent = chat.answer;

            chatMessages.appendChild(userMessage);
            chatMessages.appendChild(aiMessage);

        });

        chatMessages.scrollTop = chatMessages.scrollHeight;

    } catch (error) {

        console.error("History loading error:", error);

        chatMessages.textContent =
            "Unable to load conversation history.";

    }
}


// ==========================================
// 8. DELETE CONVERSATION
// ==========================================

async function deleteConversation(sessionId) {

    const confirmed = confirm(
        "Are you sure you want to delete this conversation?"
    );

    if (!confirmed) return;

    try {

        const response = await fetch(
            `/api/chat-history/${encodeURIComponent(sessionId)}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("Unable to delete conversation");
        }

        if (sessionId === currentSessionId) {

            currentSessionId = generateSessionId();

            localStorage.setItem(
                "currentSessionId",
                currentSessionId
            );

            document.getElementById("chatMessages").innerHTML = `
                <p class="welcome-message">
                    Start a new conversation!
                </p>
            `;

            document.getElementById("chatQuestion").value = "";

        }

        await loadSessions();

        alert("Conversation deleted successfully!");

    } catch (error) {

        console.error("Delete error:", error);

        alert("Unable to delete conversation.");

    }
}


// ==========================================
// 9. INITIALIZE FRONTEND
// ==========================================

document.addEventListener("DOMContentLoaded", async function () {

    await loadSessions();

    await loadChatHistory(currentSessionId);

    // Send message when Enter is pressed.
    const questionInput = document.getElementById("chatQuestion");

    questionInput.addEventListener("keydown", function (event) {

        if (event.key === "Enter") {
            sendChatMessage();
        }

    });

});
