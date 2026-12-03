document.addEventListener("DOMContentLoaded", () => {
    const API = "http://localhost:8083/api/notifications";
    function getCurrentUserId() {
        try {
            const user = JSON.parse(localStorage.getItem("movie_user"));
            return user && user.id ? Number(user.id) : null;
        } catch (e) {
            return null;
        }
    }
    const USER_ID = getCurrentUserId();

    const bell = document.querySelector(".notifications");
    const label = Array.from(document.querySelectorAll(".navbar *")).find(el => el.children.length === 0 && el.textContent.trim() === "Notifications");
    const badge = document.querySelector(".element-unread");

    if (!bell) return;
    if (!USER_ID) return; // not signed in, so there is nothing to show

    bell.style.cursor = "pointer";
    if (label) label.style.cursor = "pointer";

    const panel = document.createElement("div");
    panel.id = "notification-panel";
    panel.innerHTML = `
        <div class="notification-header">
            <strong>Notifications</strong>
            <button id="notification-close" type="button">×</button>
        </div>
        <div id="notification-list">Loading notifications...</div>
    `;
    document.body.appendChild(panel);

    const style = document.createElement("style");
    style.textContent = `
        #notification-panel {
            display: none;
            position: fixed;
            top: 75px;
            right: 28px;
            width: 360px;
            max-width: calc(100vw - 32px);
            max-height: 480px;
            overflow-y: auto;
            z-index: 99999;
            background: #171717;
            color: #fff;
            border: 1px solid #444;
            border-radius: 12px;
            box-shadow: 0 8px 28px rgba(0,0,0,.4);
            font-family: Arial, sans-serif;
        }
        .notification-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16px;
            border-bottom: 1px solid #383838;
        }
        #notification-close {
            background: none;
            border: 0;
            color: white;
            font-size: 24px;
            cursor: pointer;
        }
        .notification-item {
            padding: 14px 16px;
            border-bottom: 1px solid #333;
            cursor: pointer;
        }
        .notification-item:hover { background: #292929; }
        .notification-item.unread { background: #25251f; }
        .notification-item strong { display: block; margin-bottom: 6px; }
        .notification-item p {
            margin: 0 0 8px;
            color: #ccc;
            font-size: 13px;
            line-height: 1.5;
        }
        .notification-item small { color: #999; }
        .notification-empty, .notification-error {
            padding: 20px 16px;
            color: #bbb;
            font-size: 13px;
        }
        .element-unread { cursor: pointer; }
    `;
    document.head.appendChild(style);

    const list = document.getElementById("notification-list");

    function escapeHtml(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        })[char]);
    }

    function formatDate(value) {
        if (!value) return "";
        const date = new Date(value);
        return isNaN(date.getTime()) ? "" : date.toLocaleString();
    }

    async function refreshNotifications() {
        try {
            const [response, countResponse] = await Promise.all([
                fetch(`${API}/user/${USER_ID}`),
                fetch(`${API}/user/${USER_ID}/unread-count`)
            ]);

            if (!response.ok || !countResponse.ok) {
                throw new Error("Unable to load notifications.");
            }

            const notifications = await response.json();
            const unreadCount = await countResponse.json();

            if (badge) {
                badge.style.display = Number(unreadCount) > 0 ? "" : "none";
                const countText = badge.querySelector(".text-wrapper-4, .text-wrapper-11") || badge.querySelector("div");
                if (countText) countText.textContent = unreadCount;
            }

            if (!Array.isArray(notifications) || notifications.length === 0) {
                list.innerHTML = '<div class="notification-empty">No notifications yet.</div>';
                return;
            }

            list.innerHTML = notifications.map(item => {
                const unread = String(item.status).toUpperCase() === "UNREAD";

                return `
                    <div class="notification-item ${unread ? "unread" : ""}"
                         data-id="${Number(item.notificationId ?? item.id)}">
                        <strong>${escapeHtml(item.title)}</strong>
                        <p>${escapeHtml(item.message)}</p>
                        <small>${escapeHtml(formatDate(item.createdAt))}</small>
                        ${unread ? '<small> · Unread</small>' : ""}
                    </div>
                `;
            }).join("");

        } catch (error) {
            list.innerHTML = `
                <div class="notification-error">
                    Could not load notifications. Please check that Notification Service is running.
                </div>`;
            console.error(error);
        }
    }

    function openPanel() {
        panel.style.display = "block";
        refreshNotifications();
    }

    function togglePanel(event) {
        event.stopPropagation();
        panel.style.display =
            panel.style.display === "block" ? "none" : "block";

        if (panel.style.display === "block") {
            refreshNotifications();
        }
    }

    bell.addEventListener("click", togglePanel);

    if (label) {
        label.addEventListener("click", togglePanel);
    }

    document.getElementById("notification-close").addEventListener("click", () => {
        panel.style.display = "none";
    });

    panel.addEventListener("click", async event => {
        const item = event.target.closest(".notification-item");
        if (!item) return;

        const id = item.dataset.id;
        if (!id || id === "NaN") return;

        try {
            const response = await fetch(`${API}/${id}/read`, {
                method: "PUT"
            });

            if (!response.ok) {
                throw new Error("Could not mark notification as read.");
            }

            await refreshNotifications();
        } catch (error) {
            console.error(error);
            alert(error.message);
        }
    });

    document.addEventListener("click", event => {
        if (!panel.contains(event.target) &&
            !bell.contains(event.target) &&
            !(label && label.contains(event.target))) {
            panel.style.display = "none";
        }
    });

    refreshNotifications();
});

