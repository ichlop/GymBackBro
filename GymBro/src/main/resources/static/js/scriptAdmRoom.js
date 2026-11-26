let selectedRoom = "";
let selectedHour = "";
let selectedAthlete = "";
let addAthleteModal;
let targetAthleteCell;
let roomCapacity = {};

// Function to show alerts
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.role = 'alert';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;
    
    const container = document.querySelector('.container');
    container.insertBefore(alertDiv, container.firstChild);
    
    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}

// Function to show a friendly inline alert inside the "Add Athlete" modal
function showModalAlert(message, type = 'warning') {
    const alertContainer = document.getElementById('addAthleteModalAlert');
    if (!alertContainer) return;
    alertContainer.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    `;
}

document.addEventListener("DOMContentLoaded", function () {
    addAthleteModal = new bootstrap.Modal(document.getElementById("addAthleteModal"));
    fetchRooms();
});

function selectRoom(element) {
    selectedRoom = element.innerText;
    document.getElementById("selectedRoomName").innerText = selectedRoom;

    fetch(`/room/details?name=${selectedRoom}`)
        .then(response => response.json())
        .then(room => {
            if (room.id) {
                roomCapacity[selectedRoom] = room.capacity;
            }
        })
        .catch(error => console.error("Error fetching room:", error));

    updateSchedule();
}

function addAthlete(button) {
    let row = button.closest("tr");
    if (!row) return;

    targetAthleteCell = row.querySelector("td:nth-child(2)");
    selectedHour = row.cells[0].innerText.trim(); // ����� ��� 騘 (�.�. "09:00")
    selectedAthlete = "";
    document.getElementById("athleteSearch").value = "";
    document.getElementById("addAthleteModalAlert").innerHTML = "";
    
    console.log("🔴 Opening modal for hour:", selectedHour);
    
    // Εμφανίζουμε όλους τους athletes αρχικά
    searchAthletes("");
    
    addAthleteModal.show();
}

function searchAthletes(query) {
    console.log("Searching athletes with query:", query);
    fetch(`/users/search?query=${encodeURIComponent(query)}`)
        .then(response => {
            console.log("Response status:", response.status);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            console.log("Athletes data received:", data);
            let list = document.getElementById("athleteList");
            list.innerHTML = "";
            if (!data || data.length === 0) {
                list.innerHTML = '<li class="list-group-item text-center text-muted">No athletes found</li>';
                return;
            }
            data.forEach(athlete => {
                let item = document.createElement("li");
                item.className = "list-group-item list-group-item-action cursor-pointer";
                item.style.cursor = "pointer";
                item.textContent = athlete.fullName || athlete.username;
                item.onclick = (e) => {
                    // Αφαιρούμε active class από όλα τα items
                    document.querySelectorAll("#athleteList li").forEach(li => li.classList.remove("active"));
                    // Προσθέτουμε active class στο επιλεγμένο
                    e.target.classList.add("active");
                    selectedAthlete = athlete.fullName || athlete.username;
                    document.getElementById("athleteSearch").value = selectedAthlete;
                    console.log("Selected athlete:", selectedAthlete);
                };
                list.appendChild(item);
            });
        })
        .catch(error => {
            console.error("Error searching athletes:", error);
            document.getElementById("athleteList").innerHTML = '<li class="list-group-item text-center text-danger">Error loading athletes</li>';
        });
}

document.getElementById("confirmAthleteSelection").onclick = function () {
    console.log("✅ confirmAthleteSelection clicked");
    console.log("  selectedAthlete:", selectedAthlete);
    console.log("  selectedRoom:", selectedRoom);
    console.log("  selectedHour:", selectedHour);
    console.log("  targetAthleteCell:", targetAthleteCell);
    
    if (!selectedAthlete || !targetAthleteCell) {
        console.error("❌ Missing selectedAthlete or targetAthleteCell");
        showModalAlert("Please select an athlete first.");
        return;
    }

    let existingAthletes = targetAthleteCell.innerHTML.trim() === '-' ? [] :
        [...targetAthleteCell.querySelectorAll("span.athlete-entry")]
            .map(span => span.innerText.trim().replace("❌", "").trim());

    if (existingAthletes.includes(selectedAthlete)) {
        showModalAlert(`<strong>${selectedAthlete}</strong> is already booked for this time slot.`);
        return;
    }

    let maxCapacity = roomCapacity[selectedRoom] || 6;
    if (existingAthletes.length >= maxCapacity) {
        showModalAlert(`This room is full. Maximum capacity is ${maxCapacity} athlete${maxCapacity > 1 ? 's' : ''} per slot.`);
        return;
    }

    let selectedDate = document.getElementById("selectedDate").value;
    if (!selectedDate) {
        showModalAlert("Please select a date first.");
        return;
    }

    // Η selectedHour είναι ήδη μορφή "09:00" ή "9:00"
    // Πρέπει να γίνει "09:00"
    let hourParts = selectedHour.split(':');
    let formattedHour = hourParts[0].padStart(2, "0") + ":" + (hourParts[1] || "00");
    let dateTime = `${selectedDate} ${formattedHour}`;
    
    fetchWithCsrf(`/reservation/add?fullName=${encodeURIComponent(selectedAthlete)}&roomName=${encodeURIComponent(selectedRoom)}&dateTime=${encodeURIComponent(dateTime)}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" }
    })
    .then(response => response.text())
    .then(data => {
        console.log("Response from server:", data);
        if (data.includes("successfully")) {
            updateSchedule();
            showAlert("Athlete added to " + selectedHour + " slot!", "success");
            
            // Κλείνουμε το modal μόνο στην επιτυχή περίπτωση
            document.getElementById("athleteSearch").value = "";
            selectedAthlete = "";
            addAthleteModal.hide();
        } else if (data.includes("already have a reservation")) {
            // Εξάγουμε τη λεπτομέρεια του υπάρχοντος slot από το error message
            // Format: "You already have a reservation on this date in {room} at {time}"
            let details = data;
            if (data.includes("in ") && data.includes(" at ")) {
                // Εξάγουμε το room name και το time
                const startIdx = data.indexOf("in ") + 3;
                const endIdx = data.lastIndexOf(" at ");
                const room = data.substring(startIdx, endIdx);
                const time = data.substring(data.lastIndexOf(" at ") + 4);
                details = `${room} στις ${time}`;
            }
            const message = `<strong>⚠️ Ο ${selectedAthlete} έχει ήδη κλείσει θέση για αυτή την ημερομηνία</strong><br><br>Υπάρχουσα κράτηση:<br>📍 ${details}`;
            showModalAlert(message, "warning");
            // Το modal μένει ανοιχτό για να δει ο χρήστης το error message
            return;
        } else if (data.includes("membership expires") || data.includes("does not have an active membership")) {
            // Membership expiration error
            const message = `<strong>⚠️ Πρόβλημα Συνδρομής</strong><br><br>${data}`;
            showModalAlert(message, "danger");
            // Το modal μένει ανοιχτό για να δει ο χρήστης το error message
            return;
        } else if (data.includes("doesn't have available visits")) {
            // No visits remaining error
            const message = `<strong>⚠️ Ο ${selectedAthlete} δεν έχει διαθέσιμες επισκέψεις</strong><br><br>${data}`;
            showModalAlert(message, "warning");
            // Το modal μένει ανοιχτό για να δει ο χρήστης το error message
            return;
        } else {
            showAlert("Error: " + data, "danger");
            // Κλείνουμε το modal για άλλα errors
            document.getElementById("athleteSearch").value = "";
            selectedAthlete = "";
            addAthleteModal.hide();
        }
    })
    .catch(error => {
        console.error("Error adding athlete:", error);
        showAlert("Error adding athlete: " + error.message, "danger");
        // Κλείνουμε το modal όταν υπάρχει exception
        document.getElementById("athleteSearch").value = "";
        selectedAthlete = "";
        addAthleteModal.hide();
    });
};

function updateSchedule() {
    let date = document.getElementById("selectedDate").value;
    if (!selectedRoom || !date) return;

    fetch(`/reservation/getByRoom?room=${selectedRoom}&date=${date}`)
        .then(response => response.json())
        .then(scheduleData => {
            let scheduleBody = document.getElementById("scheduleBody");
            scheduleBody.innerHTML = "";

            for (let hour = 9; hour <= 22; hour++) {
                let formattedHour = `${hour.toString().padStart(2, "0")}:00`;
                let athletesList = scheduleData[formattedHour] ?
                    scheduleData[formattedHour].map(res =>
                        `<span data-reservation-id="${res.reservationId}" class="athlete-entry">
                            ${res.athleteName}
                            <button class="btn btn-danger btn-xs" style="padding: 0 4px; font-size: 10px;" onclick="deleteReservation(${res.reservationId}, '${res.athleteName}')">X</button>
                        </span>`
                    ).join("<br>") : "-";

                scheduleBody.innerHTML += `
                    <tr>
                        <td>${formattedHour}</td>
                        <td id="athletes-${hour}">${athletesList}</td>
                        <td><button class='btn btn-sm btn-primary' onclick='addAthlete(this)'>Add</button></td>
                    </tr>
                `;
            }
        })
        .catch(console.error);
}

document.getElementById("saveRoom").addEventListener("click", function() {
    const name = document.getElementById("roomName").value.trim();
    const capacity = parseInt(document.getElementById("roomCapacity").value);
    const roomType = document.getElementById("roomType").value.trim();
    const description = document.getElementById("roomDescription").value.trim();

    if (!name || isNaN(capacity) || !roomType) {
        alert("Please fill all required fields!");
        return;
    }

    fetchWithCsrf("/admin/rooms/add", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: name,
            capacity: capacity,
            roomType: roomType,
            description: description
        })
    })
    .then(response => {
        if (!response.ok) throw new Error("Room not saved!");
        return response.json();
    })
    .then(data => {
        bootstrap.Modal.getInstance(document.getElementById("addRoomModal")).hide();
        document.getElementById("addRoomForm").reset();
        // Set flag for message after reload
        sessionStorage.setItem('showRoomAddedMessage', 'true');
        // Refresh entire page
        location.reload();
    })
    .catch(error => {
        console.error("Error:", error);
        showAlert("Error saving room: " + error.message, 'danger');
    });
});

function fetchRooms() {
    fetch("/admin/rooms/list")
        .then(response => {
            if (!response.ok) throw new Error("Failed to fetch rooms");
            return response.json();
        })
        .then(rooms => {
            const roomList = document.getElementById("roomList");
            roomList.innerHTML = "";

            rooms.forEach(room => {
                const li = document.createElement("li");
                li.className = "list-group-item d-flex justify-content-between align-items-center";
                li.innerHTML = `
                    <span onclick="selectRoom(this)" class="flex-grow-1 me-2">${room.name}</span>
                    <button onclick="deleteRoom(${room.id})" class="btn btn-danger btn-sm">X</button>
                `;
                roomList.appendChild(li);
            });
        })
        .catch(error => console.error("Error fetching rooms:", error));
}

function deleteRoom(roomId) {
    // Get room name for display
    const roomElement = event.target.closest('li').querySelector('span');
    const roomName = roomElement ? roomElement.textContent : 'αυτό το δωμάτιο';
    
    // Create a nice confirmation modal
    const deleteModal = document.createElement('div');
    deleteModal.className = 'modal fade';
    deleteModal.setAttribute('tabindex', '-1');
    deleteModal.innerHTML = `
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header bg-danger text-white">
                    <h5 class="modal-title">
                        <i class="fas fa-exclamation-triangle"></i> Διαγραφή Δωματίου
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p class="fs-5 mb-3"><strong>Είστε σίγουρος ότι θέλετε να διαγράψετε το δωμάτιο <strong style="color: #e63946;">${roomName}</strong>;</strong></p>
                    <div class="alert alert-warning mb-0">
                        <i class="fas fa-info-circle"></i> 
                        <strong>Προσοχή:</strong> Όλες οι κρατήσεις για αυτό το δωμάτιο θα διαγραφούν επίσης. Η διαγραφή είναι μόνιμη και δεν μπορεί να αναιρεθεί.
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Ακύρωση</button>
                    <button type="button" class="btn btn-danger" id="confirmDeleteRoomBtn"><i class="fas fa-trash"></i> Διαγραφή Δωματίου</button>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(deleteModal);
    const modal = new bootstrap.Modal(deleteModal);
    modal.show();
    
    document.getElementById('confirmDeleteRoomBtn').onclick = function() {
        fetchWithCsrf(`/room/delete/${roomId}`, { method: 'DELETE' })
            .then(response => {
                if (response.ok) {
                    modal.hide();
                    deleteModal.remove();
                    // Set flag for message after reload
                    sessionStorage.setItem('showRoomDeletedMessage', 'true');
                    // Refresh entire page
                    location.reload();
                } else {
                    showAlert('Error deleting room', 'danger');
                    modal.hide();
                    deleteModal.remove();
                }
            })
            .catch(error => {
                console.error('Error:', error);
                showAlert('Error deleting room', 'danger');
                modal.hide();
                deleteModal.remove();
            });
    };
}

function deleteReservation(reservationId, athleteName) {
    // Create a nice confirmation modal
    const deleteModal = document.createElement('div');
    deleteModal.className = 'modal fade';
    deleteModal.setAttribute('tabindex', '-1');
    deleteModal.innerHTML = `
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header bg-danger text-white">
                    <h5 class="modal-title">
                        <i class="fas fa-exclamation-triangle"></i> Διαγραφή Κράτησης
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p class="fs-5 mb-3"><strong>Είστε σίγουρος ότι θέλετε να διαγράψετε την κράτηση του <strong style="color: #e63946;">${athleteName || 'αθλητή'}</strong>;</strong></p>
                    <p class="text-muted mb-0">
                        <i class="fas fa-info-circle"></i> 
                        Η διαγραφή είναι μόνιμη και δεν μπορεί να αναιρεθεί.
                    </p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Ακύρωση</button>
                    <button type="button" class="btn btn-danger" id="confirmDeleteReservationBtn"><i class="fas fa-trash"></i> Διαγραφή Κράτησης</button>
                </div>
            </div>
        </div>
    `;

    document.body.appendChild(deleteModal);
    const modal = new bootstrap.Modal(deleteModal);
    modal.show();

    document.getElementById('confirmDeleteReservationBtn').onclick = function() {
        fetchWithCsrf(`/reservation/delete?reservationId=${reservationId}`, { method: "DELETE" })
            .then(response => response.json())
            .then(data => {
                modal.hide();
                deleteModal.remove();
                if (data.success) {
                    showAlert('Reservation deleted successfully!', 'success');
                    updateSchedule();
                } else {
                    showAlert('Error deleting reservation', 'danger');
                }
            })
            .catch(error => {
                console.error(error);
                modal.hide();
                deleteModal.remove();
                showAlert('Error deleting reservation', 'danger');
            });
    };
}

// Check for message flags after page reload
if (sessionStorage.getItem('showRoomAddedMessage')) {
    showAlert('Room added successfully!', 'success');
    sessionStorage.removeItem('showRoomAddedMessage');
}

if (sessionStorage.getItem('showRoomDeletedMessage')) {
    showAlert('Room deleted successfully!', 'success');
    sessionStorage.removeItem('showRoomDeletedMessage');
}

// Initial page load
fetchRooms();
