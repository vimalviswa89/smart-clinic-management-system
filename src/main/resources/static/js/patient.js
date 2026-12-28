async function loadPatientDashboard() {
    const me = await initShell("PATIENT");
    if (!me) return;
    try {
        const [appointments, prescriptions, doctors] = await Promise.all([
            api("/api/appointments"),
            api("/api/prescriptions"),
            api("/api/doctors")
        ]);
        document.getElementById("stat-appointments").textContent = appointments.length;
        document.getElementById("stat-scheduled").textContent = appointments.filter((item) => item.status === "SCHEDULED").length;
        document.getElementById("stat-prescriptions").textContent = prescriptions.length;
        document.getElementById("stat-doctors").textContent = doctors.length;
        document.getElementById("upcoming-table").innerHTML = appointments
            .filter((item) => item.status === "SCHEDULED")
            .slice(0, 6)
            .map((item) => "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.doctorName +
                "</td><td>" + statusBadge(item.status) + "</td></tr>")
            .join("") || '<tr><td colspan="3" class="empty">No upcoming appointments.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadPatientDoctors() {
    const me = await initShell("PATIENT");
    if (!me) return;
    const specialitySelect = document.getElementById("search-speciality");
    try {
        const specialities = await api("/api/specialities");
        specialitySelect.innerHTML += specialities.map((item) =>
            '<option value="' + item.name + '">' + item.name + "</option>"
        ).join("");
        await renderDoctors();
        document.getElementById("search-btn").addEventListener("click", renderDoctors);
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function renderDoctors() {
    const params = new URLSearchParams();
    const name = document.getElementById("search-name").value.trim();
    const speciality = document.getElementById("search-speciality").value;
    if (name) params.set("name", name);
    if (speciality) params.set("speciality", speciality);
    const query = params.toString() ? "?" + params.toString() : "";
    const doctors = await api("/api/doctors" + query);
    document.getElementById("doctor-cards").innerHTML = doctors.map((doctor) =>
        '<article class="doctor-card"><h3>' + doctor.name + "</h3><div>" + doctor.specialityName +
        "</div><div class=\"muted\">" + doctor.phone + '</div><a class="btn small" href="/patient/doctors/' +
        doctor.id + '">View and book</a></article>'
    ).join("") || '<p class="empty">No doctors matched that search.</p>';
}

async function loadDoctorDetail() {
    const me = await initShell("PATIENT");
    if (!me) return;
    const doctorId = document.body.dataset.doctorId;
    const dateInput = document.getElementById("booking-date");
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    dateInput.min = tomorrow.toISOString().slice(0, 10);
    dateInput.value = dateInput.min;
    try {
        const doctor = await api("/api/doctors/" + doctorId);
        document.getElementById("doctor-name").textContent = doctor.name;
        document.getElementById("doctor-meta").textContent = doctor.specialityName + " · " + doctor.phone;
        const refreshSlots = async () => {
            const windows = await api("/api/doctors/" + doctorId + "/availability?date=" + dateInput.value);
            const slots = buildSlots(doctor, windows, dateInput.value);
            document.getElementById("availability-windows").textContent = windows.length
                ? "Date-specific hours: " + windows.map((item) => item.startTime + "–" + item.endTime).join(", ")
                : "Using the doctor's recurring clinic times.";
            document.getElementById("slot-list").innerHTML = slots.map((slot) =>
                '<button type="button" class="slot" data-time="' + slot + '">' + slot.slice(0, 5) + "</button>"
            ).join("") || '<p class="empty">No slots for this date.</p>';
            document.querySelectorAll(".slot").forEach((button) => {
                button.addEventListener("click", () => {
                    document.querySelectorAll(".slot").forEach((item) => item.classList.remove("selected"));
                    button.classList.add("selected");
                    document.getElementById("appointmentTime").value = dateInput.value + "T" + button.dataset.time;
                });
            });
        };
        dateInput.addEventListener("change", refreshSlots);
        await refreshSlots();
        document.getElementById("booking-form").addEventListener("submit", async (event) => {
            event.preventDefault();
            try {
                await api("/api/appointments", {
                    method: "POST",
                    body: JSON.stringify({
                        doctorId: Number(doctorId),
                        appointmentTime: document.getElementById("appointmentTime").value,
                        reason: event.target.reason.value
                    })
                });
                showToast("Appointment booked");
                window.location.href = "/patient/appointments";
            } catch (error) {
                showToast(error.message, "error");
            }
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}

function buildSlots(doctor, windows, date) {
    if (windows.length) {
        const slots = [];
        windows.forEach((window) => {
            let current = window.startTime;
            while (current < window.endTime) {
                slots.push(normalizeTime(current));
                current = addMinutes(current, window.slotDurationMinutes || 30);
            }
        });
        return slots;
    }
    return Array.from(doctor.availabilityTimes || []).map(normalizeTime).sort();
}

function normalizeTime(value) {
    return value.length === 5 ? value + ":00" : value;
}

function addMinutes(time, minutes) {
    const [hours, mins] = time.split(":").map(Number);
    const date = new Date(2000, 0, 1, hours, mins + minutes);
    return String(date.getHours()).padStart(2, "0") + ":" + String(date.getMinutes()).padStart(2, "0") + ":00";
}

async function loadPatientAppointments() {
    const me = await initShell("PATIENT");
    if (!me) return;
    try {
        const appointments = await api("/api/appointments");
        document.getElementById("appointment-table").innerHTML = appointments.map((item) => {
            const cancel = item.status === "SCHEDULED"
                ? '<button class="btn small danger cancel-btn" data-id="' + item.id + '" type="button">Cancel</button>'
                : "";
            return "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.doctorName + "</td><td>" +
                (item.reason || "—") + "</td><td>" + statusBadge(item.status) + "</td><td>" + cancel + "</td></tr>";
        }).join("") || '<tr><td colspan="5" class="empty">No appointments yet.</td></tr>';
        document.querySelectorAll(".cancel-btn").forEach((button) => {
            button.addEventListener("click", async () => {
                try {
                    await api("/api/appointments/" + button.dataset.id + "/cancel", { method: "PUT" });
                    showToast("Appointment cancelled");
                    loadPatientAppointments();
                } catch (error) {
                    showToast(error.message, "error");
                }
            });
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadPatientPrescriptions() {
    const me = await initShell("PATIENT");
    if (!me) return;
    try {
        const prescriptions = await api("/api/prescriptions");
        document.getElementById("prescription-table").innerHTML = prescriptions.map((item) =>
            "<tr><td>" + item.medication + "</td><td>" + item.dosage + "</td><td>" + item.instructions +
            "</td><td>" + formatDateTime(item.createdAt) + "</td></tr>"
        ).join("") || '<tr><td colspan="4" class="empty">No prescriptions yet.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadPatientProfile() {
    const me = await initShell("PATIENT");
    if (!me) return;
    const form = document.getElementById("profile-form");
    try {
        const patient = await api("/api/patients/" + me.profileId);
        form.name.value = patient.name;
        form.phone.value = patient.phone;
        form.dateOfBirth.value = patient.dateOfBirth || "";
        form.gender.value = patient.gender || "";
        form.address.value = patient.address || "";
        form.allergies.value = Array.from(patient.allergies || []).join(", ");
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            try {
                await api("/api/patients/" + me.profileId, {
                    method: "PUT",
                    body: JSON.stringify({
                        name: form.name.value,
                        phone: form.phone.value,
                        dateOfBirth: form.dateOfBirth.value || null,
                        gender: form.gender.value,
                        address: form.address.value,
                        allergies: form.allergies.value.split(",").map((item) => item.trim()).filter(Boolean)
                    })
                });
                showToast("Profile updated");
            } catch (error) {
                showToast(error.message, "error");
            }
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}
