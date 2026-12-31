const form = document.querySelector("#backend-form");
const urlInput = document.querySelector("#backend-url");
const backendList = document.querySelector("#backend-list");
const emptyState = document.querySelector("#empty-state");
const message = document.querySelector("#message");
const refreshButton = document.querySelector("#refresh");

function showMessage(text, kind = "") {
    message.textContent = text;
    message.className = kind ? `message ${kind}` : "message";
}

async function api(path, options = {}) {
    const response = await fetch(path, options);
    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            throw new Error("The server returned an unreadable response.");
        }
    }
    if (!response.ok) {
        throw new Error(data?.message || `Request failed (${response.status}).`);
    }
    return data;
}

function backendRow(backend) {
    const item = document.createElement("li");
    item.className = "backend-item";

    const details = document.createElement("div");
    details.className = "backend-details";

    const url = document.createElement("p");
    url.className = "backend-url";
    url.textContent = backend.url;

    const metadata = document.createElement("div");
    metadata.className = "metadata";

    const health = document.createElement("span");
    health.className = backend.healthy ? "badge healthy" : "badge unhealthy";
    health.textContent = backend.healthy ? "Healthy" : "Unhealthy";

    const count = document.createElement("span");
    count.textContent = `Requests: ${backend.requestsHandled}`;

    const checked = document.createElement("span");
    if (backend.lastCheckedAt) {
        const date = new Date(backend.lastCheckedAt);
        checked.textContent = `Checked ${Number.isNaN(date.getTime()) ? backend.lastCheckedAt : date.toLocaleTimeString()}`;
    } else {
        checked.textContent = "Not checked yet";
    }

    metadata.append(health, count, checked);
    if (backend.lastHealthError) {
        const error = document.createElement("p");
        error.className = "health-error";
        error.textContent = backend.lastHealthError;
        details.append(url, metadata, error);
    } else {
        details.append(url, metadata);
    }

    const remove = document.createElement("button");
    remove.className = "button button-secondary";
    remove.type = "button";
    remove.textContent = "Remove";
    remove.setAttribute("aria-label", `Remove backend ${backend.url}`);
    remove.addEventListener("click", () => deleteBackend(backend, remove));

    item.append(details, remove);
    return item;
}

async function loadBackends() {
    refreshButton.disabled = true;
    try {
        const backends = await api("/api/backends");
        backendList.replaceChildren(...backends.map(backendRow));
        emptyState.hidden = backends.length > 0;
        showMessage(`${backends.length} backend${backends.length === 1 ? "" : "s"} loaded.`, "success");
    } catch (error) {
        showMessage(error.message || "Could not load backends.", "error");
        backendList.replaceChildren();
        emptyState.hidden = true;
    } finally {
        refreshButton.disabled = false;
    }
}

async function deleteBackend(backend, button) {
    button.disabled = true;
    try {
        await api(`/api/backends/${encodeURIComponent(backend.id)}`, { method: "DELETE" });
        showMessage("Backend removed.", "success");
        await loadBackends();
    } catch (error) {
        showMessage(error.message || "Could not remove backend.", "error");
        button.disabled = false;
    }
}

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!form.reportValidity()) {
        return;
    }

    const parsed = new URL(urlInput.value);
    if (parsed.protocol !== "http:" && parsed.protocol !== "https:") {
        showMessage("Only HTTP and HTTPS backend URLs are supported.", "error");
        return;
    }

    const submit = form.querySelector('button[type="submit"]');
    submit.disabled = true;
    try {
        await api("/api/backends", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ url: urlInput.value.trim() })
        });
        form.reset();
        showMessage("Backend registered; its first health check is starting.", "success");
        await loadBackends();
    } catch (error) {
        showMessage(error.message || "Could not register backend.", "error");
    } finally {
        submit.disabled = false;
    }
});

refreshButton.addEventListener("click", loadBackends);
loadBackends();
window.setInterval(loadBackends, 10000);
