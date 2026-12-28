
const fileInput = document.getElementById("fileInput");
const fileName = document.getElementById("fileName");
const analyzeBtn = document.getElementById("analyzeBtn");
const statusText = document.getElementById("status");
const results = document.getElementById("results");

fileInput.addEventListener("change", () => {
    const file = fileInput.files[0];

    fileName.textContent = file
        ? file.name
        : "No file selected";

    statusText.textContent = "";
});

analyzeBtn.addEventListener("click", async () => {
    const file = fileInput.files[0];

    if (!file) {
        statusText.textContent = "Please select a Java file first.";
        return;
    }

    if (!file.name.toLowerCase().endsWith(".java")) {
        statusText.textContent = "Only Java files are allowed.";
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    analyzeBtn.disabled = true;
    analyzeBtn.textContent = "Analyzing...";
    statusText.textContent = "Please wait while we analyze your code.";
    results.hidden = true;

    try {
        const response = await fetch("/api/analyze", {
            method: "POST",
            body: formData
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Analysis failed.");
        }

        document.getElementById("score").textContent =
            data.qualityScore + "/100";

        document.getElementById("lines").textContent =
            data.linesOfCode;

        document.getElementById("classes").textContent =
            data.classCount;

        document.getElementById("methods").textContent =
            data.methodCount;

        document.getElementById("issues").textContent =
            data.issueCount;

        const issueList = document.getElementById("issueList");
        issueList.replaceChildren();

        if (data.issues.length === 0) {
            const message = document.createElement("p");
            message.textContent = "No issues detected. Great work!";
            issueList.appendChild(message);
        } else {
            data.issues.forEach(issue => {
                const card = document.createElement("div");
                card.className = "issue-card";

                const heading = document.createElement("h4");
                heading.textContent = issue.rule;

                const severity = document.createElement("span");
                severity.className = "severity";
                severity.textContent = issue.severity;

                const message = document.createElement("p");
                message.textContent =
                    "Line " + issue.line + ": " + issue.message;

                const suggestion = document.createElement("p");
                suggestion.textContent =
                    "Suggestion: " + issue.suggestion;

                card.append(heading, severity, message, suggestion);
                issueList.appendChild(card);
            });
        }

        document.getElementById("reportNote").textContent = data.note;

        results.hidden = false;
        statusText.textContent = "Analysis completed successfully!";

    } catch (error) {
        statusText.textContent = error.message;
    } finally {
        analyzeBtn.disabled = false;
        analyzeBtn.textContent = "Analyze Code";
    }
});
