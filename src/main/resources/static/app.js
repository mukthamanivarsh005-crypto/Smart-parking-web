const api = "/api";

async function request(url, options = {}) {
    const response = await fetch(api + url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(data.message || "Something went wrong");
    }
    return data;
}

async function loadDashboard() {
    try {
        const [stats, slots, parked, history] = await Promise.all([
            request("/stats"),
            request("/slots"),
            request("/vehicles/parked"),
            request("/vehicles/history")
        ]);

        document.getElementById("totalSlots").textContent = stats.totalSlots;
        document.getElementById("availableSlots").textContent = stats.availableSlots;
        document.getElementById("occupiedSlots").textContent = stats.occupiedSlots;
        document.getElementById("parkedVehicles").textContent = stats.parkedVehicles;

        renderSlots(slots);
        renderParked(parked);
        renderHistory(history);
    } catch (error) {
        showToast(error.message);
    }
}

function renderSlots(slots) {
    document.getElementById("slotGrid").innerHTML = slots.map(slot => `
        <div class="slot ${slot.status === "OCCUPIED" ? "occupied" : ""}">
            <div class="slot-number">${escapeHtml(slot.slotNumber)}</div>
            <div class="slot-type">${escapeHtml(slot.vehicleType)}</div>
            <div class="slot-status">${slot.status}</div>
        </div>
    `).join("");
}

function renderParked(vehicles) {
    const el = document.getElementById("parkedList");

    if (!vehicles.length) {
        el.innerHTML = '<div class="result-card empty">No vehicles are currently parked.</div>';
        return;
    }

    el.innerHTML = vehicles.map(v => `
        <div class="vehicle-row">
            <div class="vehicle-top">
                <span>${escapeHtml(v.vehicleNumber)}</span>
                <span>${escapeHtml(v.slotNumber)}</span>
            </div>
            <div class="vehicle-meta">${escapeHtml(v.ownerName)} · ${escapeHtml(v.vehicleType)} · ${formatDate(v.entryTime)}</div>
        </div>
    `).join("");
}

function renderHistory(history) {
    const el = document.getElementById("historyList");

    if (!history.length) {
        el.innerHTML = '<div class="result-card empty">No parking history yet.</div>';
        return;
    }

    el.innerHTML = history.slice(0, 5).map(v => `
        <div class="vehicle-row">
            <div class="vehicle-top">
                <span>${escapeHtml(v.vehicleNumber)}</span>
                <span>₹${Number(v.parkingFee).toFixed(2)}</span>
            </div>
            <div class="vehicle-meta">${escapeHtml(v.slotNumber)} · Exited ${formatDate(v.exitTime)}</div>
        </div>
    `).join("");
}

document.getElementById("vehicleForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const message = document.getElementById("formMessage");
    message.className = "message";

    try {
        const vehicle = await request("/vehicles", {
            method: "POST",
            body: JSON.stringify({
                vehicleNumber: document.getElementById("vehicleNumber").value,
                ownerName: document.getElementById("ownerName").value,
                vehicleType: document.getElementById("vehicleType").value
            })
        });

        message.className = "message success";
        message.textContent = `✓ Vehicle parked in ${vehicle.slotNumber}.`;
        event.target.reset();
        await loadDashboard();
    } catch (error) {
        message.className = "message error";
        message.textContent = error.message;
    }
});

async function searchVehicle() {
    const number = document.getElementById("searchNumber").value.trim();
    const result = document.getElementById("searchResult");

    if (!number) {
        result.className = "result-card empty";
        result.textContent = "Enter a vehicle number.";
        return;
    }

    try {
        const v = await request(`/vehicles/search?number=${encodeURIComponent(number)}`);

        result.className = "result-card";
        result.innerHTML = `
            <div class="detail-row"><span>Vehicle</span><strong>${escapeHtml(v.vehicleNumber)}</strong></div>
            <div class="detail-row"><span>Owner</span><strong>${escapeHtml(v.ownerName)}</strong></div>
            <div class="detail-row"><span>Type</span><strong>${escapeHtml(v.vehicleType)}</strong></div>
            <div class="detail-row"><span>Slot</span><strong>${escapeHtml(v.slotNumber)}</strong></div>
            <div class="detail-row"><span>Entry</span><strong>${formatDate(v.entryTime)}</strong></div>
            <div class="detail-row"><span>Status</span><strong>${escapeHtml(v.status)}</strong></div>
            <button class="exit-btn" onclick="exitVehicle('${encodeURIComponent(v.vehicleNumber)}')">Vehicle Exit & Generate Bill</button>
        `;
    } catch (error) {
        result.className = "result-card empty";
        result.textContent = error.message;
    }
}

async function exitVehicle(encodedNumber) {
    try {
        const v = await request(`/vehicles/exit?number=${encodedNumber}`, {
            method: "POST"
        });

        document.getElementById("searchResult").className = "result-card";
        document.getElementById("searchResult").innerHTML = `
            <div class="detail-row"><span>Vehicle</span><strong>${escapeHtml(v.vehicleNumber)}</strong></div>
            <div class="detail-row"><span>Slot</span><strong>${escapeHtml(v.slotNumber)}</strong></div>
            <div class="detail-row"><span>Exit</span><strong>${formatDate(v.exitTime)}</strong></div>
            <div class="detail-row"><span>Parking Fee</span><strong>₹${Number(v.parkingFee).toFixed(2)}</strong></div>
            <div class="detail-row"><span>Status</span><strong>EXITED</strong></div>
        `;

        showToast("Vehicle exit completed");
        await loadDashboard();
    } catch (error) {
        showToast(error.message);
    }
}

function formatDate(value) {
    if (!value) return "-";
    const d = new Date(value);
    return d.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        hour: "2-digit",
        minute: "2-digit"
    });
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function showToast(message) {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.classList.add("show");
    setTimeout(() => toast.classList.remove("show"), 2800);
}

loadDashboard();
