async function loadDoctorDashboard() {
    const me = await initShell("DOCTOR");
    if (!me) return;
    try {
        const [appointments, prescriptions] = await Promise.all([
            api("/api/appointments"),
            api("/api/prescriptions")
        ]);
        document.getElementById("stat-total").textContent = appointments.length;
        document.getElementById("stat-scheduled").textContent = appointments.filter((item) => item.status === "SCHEDULED").length;
        document.getElementById("stat-completed").textContent = appointments.filter((item) => item.status === "COMPLETED").length;
        document.getElementById("stat-prescriptions").textContent = prescriptions.length;
        const upcoming = appointments.filter((item) => item.status === "SCHEDULED").slice(0, 6);
        document.getElementById("upcoming-table").innerHTML = upcoming.map((item) =>
            "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.patientName + "</td><td>" +
            statusBadge(item.status) + '</td><td><a href="/doctor/patients/' + item.patientId + '">View patient</a></td></tr>'
        ).join("") || '<tr><td colspan="4" class="empty">No upcoming appointments.</td></tr>';
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadDoctorAppointments() {
    const me = await initShell("DOCTOR");
    if (!me) return;
    try {
        const appointments = await api("/api/appointments");
        document.getElementById("appointment-table").innerHTML = appointments.map((item) => {
            const actions = [
                '<a href="/doctor/patients/' + item.patientId + '">Patient</a>'
            ];
            if (item.status === "SCHEDULED") {
                actions.push('<select data-id="' + item.id + '" class="status-select"><option value="">Update</option><option>COMPLETED</option><option>NO_SHOW</option><option>CANCELLED</option></select>');
            }
            return "<tr><td>" + formatDateTime(item.appointmentTime) + "</td><td>" + item.patientName + "</td><td>" +
                (item.reason || "—") + "</td><td>" + statusBadge(item.status) + "</td><td>" + actions.join(" ") + "</td></tr>";
        }).join("") || '<tr><td colspan="5" class="empty">No appointments assigned.</td></tr>';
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
                    loadDoctorAppointments();
                } catch (error) {
                    showToast(error.message, "error");
                }
            });
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadDoctorPatient() {
    const me = await initShell("DOCTOR");
    if (!me) return;
    try {
        const patient = await api("/api/patients/" + document.body.dataset.patientId);
        document.getElementById("patient-card").innerHTML =
            "<h2>" + patient.name + "</h2>" +
            "<p>Email: " + patient.email + "</p>" +
            "<p>Phone: " + patient.phone + "</p>" +
            "<p>Date of birth: " + (patient.dateOfBirth || "—") + "</p>" +
            "<p>Gender: " + (patient.gender || "—") + "</p>" +
            "<p>Address: " + (patient.address || "—") + "</p>" +
            "<p>Allergies: " + ((patient.allergies && patient.allergies.length) ? Array.from(patient.allergies).join(", ") : "None recorded") + "</p>";
    } catch (error) {
        showToast(error.message, "error");
    }
}

async function loadDoctorPrescriptions() {
    const me = await initShell("DOCTOR");
    if (!me) return;
    try {
        const [appointments, prescriptions] = await Promise.all([
            api("/api/appointments"),
            api("/api/prescriptions")
        ]);
        document.getElementById("appointmentId").innerHTML = appointments.map((item) =>
            '<option value="' + item.id + '">' + item.patientName + " · " + formatDateTime(item.appointmentTime) + "</option>"
        ).join("");
        document.getElementById("prescription-table").innerHTML = prescriptions.map((item) =>
            "<tr><td>" + item.medication + "</td><td>" + item.dosage + "</td><td>#" + item.appointmentId + "</td></tr>"
        ).join("") || '<tr><td colspan="3" class="empty">No prescriptions yet.</td></tr>';
        document.getElementById("prescription-form").addEventListener("submit", async (event) => {
            event.preventDefault();
            const form = event.target;
            try {
                await api("/api/prescriptions", {
                    method: "POST",
                    body: JSON.stringify({
                        appointmentId: Number(form.appointmentId.value),
                        medication: form.medication.value,
                        dosage: form.dosage.value,
                        instructions: form.instructions.value
                    })
                });
                showToast("Prescription saved");
                window.location.reload();
            } catch (error) {
                showToast(error.message, "error");
            }
        });
    } catch (error) {
        showToast(error.message, "error");
    }
}
