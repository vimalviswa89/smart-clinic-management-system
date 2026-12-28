async function loadAdminDashboard() {
    const me = await initShell("ADMIN");
    if (!me) return;
    try {
        const [doctors, patients, appointments] = await Promise.all([
            api("/api/doctors"),
            api("/api/patients"),
            api("/api/appointments")
        ]);
        document.getElementById("stat-doctors").textContent = doctors.length;
        document.getElementById("stat-patients").textContent = patients.length;
        document.getElementById("stat-appointments").textContent = appointments.length;
        document.getElementById("stat-scheduled").textContent = appointments.filter((item) => item.status === "SCHEDULED").length;
        const rows = appointments.slice(-6).reverse().map((item) =>
            "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.doctorName + "</td><td>" +
            item.patientName + "</td><td>" + statusBadge(item.status) + "</td></tr>"
        ).join("");
        document.getElementById("recent-appointments").innerHTML = rows || '<tr><td colspan="4" class="empty">No appointments yet.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadAdminDoctors() {
    const me = await initShell("ADMIN");
    if (!me) return;
    try {
        const doctors = await api("/api/doctors");
        document.getElementById("doctor-table").innerHTML = doctors.map((doctor) =>
            "<tr><td>" + doctor.name + "</td><td>" + doctor.specialityName + "</td><td>" + doctor.phone +
            "</td><td>" + (doctor.active ? "Active" : "Inactive") +
            '</td><td><a class="btn small secondary" href="/admin/doctors/' + doctor.id + '/edit">Edit</a></td></tr>'
        ).join("") || '<tr><td colspan="5" class="empty">No doctors found.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadAdminPatients() {
    const me = await initShell("ADMIN");
    if (!me) return;
    try {
        const patients = await api("/api/patients");
        document.getElementById("patient-table").innerHTML = patients.map((patient) =>
            "<tr><td>" + patient.name + "</td><td>" + patient.email + "</td><td>" + patient.phone +
            "</td><td>" + (patient.gender || "—") + "</td></tr>"
        ).join("") || '<tr><td colspan="4" class="empty">No patients found.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadAdminAppointments() {
    const me = await initShell("ADMIN");
    if (!me) return;
    try {
        const appointments = await api("/api/appointments");
        document.getElementById("appointment-table").innerHTML = appointments.map((item) => {
            const actions = item.status === "SCHEDULED"
                ? '<select data-id="' + item.id + '" class="status-select"><option value="">Update</option><option>COMPLETED</option><option>NO_SHOW</option><option>CANCELLED</option></select>'
                : "";
            return "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.doctorName + "</td><td>" +
                item.patientName + "</td><td>" + (item.reason || "—") + "</td><td>" + statusBadge(item.status) +
                "</td><td>" + actions + "</td></tr>";
        }).join("") || '<tr><td colspan="6" class="empty">No appointments found.</td></tr>';
        document.querySelectorAll(".status-select").forEach((select) => {
            select.addEventListener("change", async () => {
                if (!select.value) return;
                try {
                    if (select.value === "CANCELLED") {
                        await api("/api/appointments/" + select.dataset.id + "/cancel", { method: "PUT" });
                    } else {
                        await api("/api/appointments/" + select.dataset.id + "/status", {
                            method: "PUT",
                            body: JSON.stringify({ status: select.value })
                        });
                    }
                    showToast("Appointment updated");
                    loadAdminAppointments();
                } catch (error) {
                    showToast(error.message, "error");
                }
            });
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadDoctorForm() {
    const me = await initShell("ADMIN");
    if (!me) return;
    const doctorId = document.body.dataset.doctorId;
    const form = document.getElementById("doctor-form");
    try {
        const specialities = await api("/api/specialities");
        document.getElementById("specialityId").innerHTML = specialities.map((item) =>
            '<option value="' + item.id + '">' + item.name + "</option>"
        ).join("");
        if (doctorId) {
            document.getElementById("form-title").textContent = "Edit doctor";
            const doctor = await api("/api/doctors/" + doctorId);
            form.name.value = doctor.name;
            form.email.value = doctor.email;
            form.phone.value = doctor.phone;
            form.specialityId.value = doctor.specialityId;
            form.active.value = String(doctor.active);
            form.availabilityTimes.value = Array.from(doctor.availabilityTimes || []).join(", ");
        }
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            const times = form.availabilityTimes.value.split(",").map((value) => value.trim()).filter(Boolean)
                .map((value) => value.length === 5 ? value + ":00" : value);
            const payload = {
                name: form.name.value,
                email: form.email.value,
                phone: form.phone.value,
                specialityId: Number(form.specialityId.value),
                availabilityTimes: times,
                active: form.active.value === "true"
            };
            if (form.password.value) payload.password = form.password.value;
            if (!doctorId && !payload.password) {
                showToast("Password is required when creating a doctor", "error");
                return;
            }
            try {
                if (doctorId) {
                    await api("/api/doctors/" + doctorId, { method: "PUT", body: JSON.stringify(payload) });
                } else {
                    await api("/api/doctors", { method: "POST", body: JSON.stringify(payload) });
                }
                showToast("Doctor saved");
                window.location.href = "/admin/doctors";
            } catch (error) {
                showToast(error.message, "error");
            }
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}
