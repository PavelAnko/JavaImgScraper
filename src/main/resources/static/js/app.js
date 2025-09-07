document.addEventListener("DOMContentLoaded", () => {
    const button = document.getElementById("scrapeBtn");
    button.addEventListener("click", scrapeImages);

    document.getElementById("urlInput").addEventListener("keypress", (e) => {
        if (e.key === "Enter") scrapeImages();
    });
});

async function scrapeImages() {
    const url = document.getElementById("urlInput").value;
    const resultsDiv = document.getElementById("results");
    const errorDiv = document.getElementById("error");
    const loadingDiv = document.getElementById("loading");

    resultsDiv.innerHTML = "";
    errorDiv.innerHTML = "";
    loadingDiv.style.display = "block";

    if (!url) {
        loadingDiv.style.display = "none";
        errorDiv.innerText = "Будь ласка, введіть URL!";
        return;
    }

    try {
        const response = await fetch(`/api/scraper?url=${encodeURIComponent(url)}`);
        if (!response.ok) throw new Error("Помилка сервера");

        const images = await response.json();
        loadingDiv.style.display = "none";

        if (images.length === 0) {
            resultsDiv.innerHTML = "<p>Зображення не знайдено.</p>";
            return;
        }

        images.forEach(imgUrl => {
            const card = document.createElement("div");
            card.classList.add("image-card");

            const img = document.createElement("img");
            img.src = imgUrl;
            img.alt = "scraped image";

            const downloadBtn = document.createElement("button");
            downloadBtn.classList.add("download-btn");
            downloadBtn.innerText = "Завантажити";

            downloadBtn.addEventListener("click", () => {
                const link = document.createElement("a");
                link.href = `/api/download?url=${encodeURIComponent(imgUrl)}`;
                link.setAttribute("download", "");
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
            });

            card.appendChild(img);
            card.appendChild(downloadBtn);
            resultsDiv.appendChild(card);
        });
    } catch (e) {
        loadingDiv.style.display = "none";
        errorDiv.innerText = "Сталася помилка: " + e.message;
    }
}
