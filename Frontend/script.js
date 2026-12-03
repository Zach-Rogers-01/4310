const API = "http://localhost:8090";

async function request(url, options = {}) {
    const response = await fetch(`${API}${url}`, options);
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || data.message || "Request failed.");
    return data;
}

async function addMeal() {
    const day = document.getElementById("day").value.trim();
    const name = document.getElementById("mealName").value.trim();
    const calories = Number(document.getElementById("calories").value);
    if (!day || !name || !Number.isInteger(calories) || calories < 0) {
        alert("Enter a day, meal name, and a non-negative whole number of calories."); return;
    }
    try {
        await request("/meals", { method: "POST", headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ day, name, calories }) });
        document.getElementById("mealName").value = "";
        document.getElementById("calories").value = "";
        await loadMeals();
    } catch (error) { alert(error.message); }
}

async function loadMeals() {
    const day = document.getElementById("day").value.trim();
    if (!day) { alert("Enter a day first."); return; }
    try {
        const [meals, summary] = await Promise.all([
            request(`/tracking?day=${encodeURIComponent(day)}`),
            request(`/summary?day=${encodeURIComponent(day)}`)
        ]);
        const list = document.getElementById("mealList"); list.replaceChildren();
        meals.forEach(meal => {
            const li = document.createElement("li");
            const details = document.createElement("span");
            const strong = document.createElement("strong"); strong.textContent = meal.name;
            details.append(strong, document.createElement("br"), document.createTextNode(`${meal.calories} calories`));
            const button = document.createElement("button"); button.textContent = "Remove";
            button.addEventListener("click", () => removeMeal(day, meal.name));
            li.append(details, button); list.appendChild(li);
        });
        const total = document.createElement("li");
        const label = document.createElement("strong"); label.textContent = `Total Calories: ${summary.totalCalories}`;
        total.appendChild(label); list.appendChild(total);
    } catch (error) { alert(error.message); }
}

async function removeMeal(day, mealName) {
    try {
        await request(`/meals?day=${encodeURIComponent(day)}&meal=${encodeURIComponent(mealName)}`, { method: "DELETE" });
        await loadMeals();
    } catch (error) { alert(error.message); }
}

async function exportMeals() {
    try {
        const job = await request("/export", { method: "POST" });
        alert(`Export started (${job.jobId}). The file will be saved when processing finishes.`);
        pollExport(job.jobId);
    } catch (error) { alert(error.message); }
}

async function pollExport(jobId) {
    try {
        const result = await request(`/export?id=${encodeURIComponent(jobId)}`);
        if (result.status === "COMPLETE") { alert("Export complete: exports/meals.txt"); return; }
        if (result.status === "QUEUED" || result.status === "RUNNING") setTimeout(() => pollExport(jobId), 1000);
    } catch (error) { console.error("Could not check export status:", error); }
}
