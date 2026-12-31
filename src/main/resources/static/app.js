const fileInput = document.getElementById("fileInput");
const fileName = document.getElementById("fileName");
const analyzeBtn = document.getElementById("analyzeBtn");
const status = document.getElementById("status");
const results = document.getElementById("results");

fileInput.addEventListener("change", () => {
    fileName.textContent = fileInput.files.length
        ? fileInput.files[0].name
        : "No file selected";
});

analyzeBtn.addEventListener("click", async () => {
    const file = fileInput.files[0];

    if (!file) {
        status.textContent = "Please select a Java file.";
        return;
    }

    const formData = new FormData();
    formData.append("file", file);

    status.textContent = "Analyzing your Java code...";
    analyzeBtn.disabled = true;

    try {
        const response = await fetch("/api/analyze", {
            method: "POST",
            body: formData
        });

        const report = await response.json();

        if (!response.ok) {
            throw new Error(report.detail || report.message || "Analysis failed.");
        }

        document.getElementById("score").textContent = report.qualityScore;
        document.getElementById("lines").textContent = report.linesOfCode;
        document.getElementById("classes").textContent = report.classCount;
        document.getElementById("methods").textContent = report.methodCount;
        document.getElementById("issues").textContent = report.issueCount;
        document.getElementById("reportNote").textContent = report.note || "";

        const issueList = document.getElementById("issueList");
        issueList.replaceChildren();

        report.issues.forEach(issue => {
            const item = document.createElement("div");
            item.textContent =
                `${issue.severity} | ${issue.rule} | Line ${issue.line}: ${issue.message} Suggestion: ${issue.suggestion}`;
            issueList.appendChild(item);
        });

        results.hidden = false;
        status.textContent = "Analysis completed successfully!";
    } catch (error) {
        status.textContent = error.message;
    } finally {
        analyzeBtn.disabled = false;
    }
});
