let ws;

function connect() {
    const username = document.getElementById("username").value;

    if (!username) {
        alert("Please enter a username");
        return;
    }

    // CORRECTED URL - using /demo_war_exploded context path
    const wsUrl = "ws://localhost:8080/demo_war_exploded/chat/" + username;
    console.log("Connecting to: " + wsUrl);

    ws = new WebSocket(wsUrl);

    ws.onopen = function(event) {
        console.log("Connected to chat server");
        const log = document.getElementById("log");
        log.value += "Connected to chat as " + username + "\n";
    };

    ws.onmessage = function(event) {
        const log = document.getElementById("log");
        console.log("Received: " + event.data);

        try {
            const message = JSON.parse(event.data);
            log.value += message.from + ": " + message.content + "\n";
            log.scrollTop = log.scrollHeight;
        } catch(e) {
            console.error("Error parsing message:", e);
        }
    };

    ws.onerror = function(error) {
        console.error("WebSocket error: ", error);
        const log = document.getElementById("log");
        log.value += "Error: Could not connect to chat server\n";
    };

    ws.onclose = function(event) {
        console.log("Disconnected from chat server");
        const log = document.getElementById("log");
        log.value += "Disconnected from chat\n";
    };
}

function send() {
    if (!ws || ws.readyState !== WebSocket.OPEN) {
        alert("Not connected to chat server. Please connect first.");
        return;
    }

    const content = document.getElementById("msg").value;
    if (!content.trim()) {
        alert("Please enter a message");
        return;
    }

    const message = {
        content: content
    };

    const jsonContent = JSON.stringify(message);
    console.log("Sending: " + jsonContent);
    ws.send(jsonContent);
    document.getElementById("msg").value = "";
}