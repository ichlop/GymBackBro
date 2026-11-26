let selectedAthlete = null;
let selectedPackage = null;
let addPackageModal;

document.addEventListener("DOMContentLoaded", function () {
    addPackageModal = new bootstrap.Modal(document.getElementById("addPackageModal"));
    loadPackages();
    loadAthletes();
    setDefaultStartDate();
});

// Set today as default start date
function setDefaultStartDate() {
    const today = new Date().toISOString().split('T')[0];
    document.getElementById("startDate").value = today;
}

// Load all active packages
function loadPackages() {
    fetch("/api/membership-packages/active")
        .then(response => response.json())
        .then(packages => {
            const packageList = document.getElementById("packageList");
            const packageSelect = document.getElementById("packageSelect");
            
            packageList.innerHTML = "";
            packageSelect.innerHTML = '<option value="">-- Select Package --</option>';
            
            packages.forEach(pkg => {
                // Add to list
                const li = document.createElement("li");
                li.className = "list-group-item";
                li.innerHTML = `
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="mb-1">${pkg.name}</h6>
                            <small class="text-muted">${pkg.membershipType} - ${pkg.duration} - €${pkg.price}</small>
                        </div>
                        <button class="btn btn-danger btn-sm" onclick="deletePackage(${pkg.id})">Delete</button>
                    </div>
                `;
                packageList.appendChild(li);
                
                // Add to select
                const option = document.createElement("option");
                option.value = pkg.id;
                option.text = `${pkg.name} (€${pkg.price})`;
                packageSelect.appendChild(option);
            });
        })
        .catch(error => console.error("Error loading packages:", error));
}

// Load all athletes
function loadAthletes() {
    fetch("/users/search?query=")
        .then(response => response.json())
        .then(athletes => {
            const athleteSelect = document.getElementById("athleteSelect");
            athleteSelect.innerHTML = '<option value="">-- Select Athlete --</option>';
            
            athletes.forEach(athlete => {
                const option = document.createElement("option");
                option.value = athlete.id;
                option.text = athlete.fullName;
                athleteSelect.appendChild(option);
            });
        })
        .catch(error => console.error("Error loading athletes:", error));
}

// Search athletes
document.getElementById("athleteSearch").addEventListener("input", function (e) {
    const query = e.target.value;
    fetch(`/users/search?query=${encodeURIComponent(query)}`)
        .then(response => response.json())
        .then(athletes => {
            const athleteSelect = document.getElementById("athleteSelect");
            athleteSelect.innerHTML = '<option value="">-- Select Athlete --</option>';
            
            athletes.forEach(athlete => {
                const option = document.createElement("option");
                option.value = athlete.id;
                option.text = athlete.fullName;
                athleteSelect.appendChild(option);
            });
        })
        .catch(error => console.error("Error searching athletes:", error));
});

// Save new package
document.getElementById("savePackageBtn").addEventListener("click", function () {
    const name = document.getElementById("packageName").value.trim();
    const membershipType = document.getElementById("membershipType").value;
    const duration = document.getElementById("duration").value;
    const price = parseFloat(document.getElementById("price").value);
    const pilatesVisits = document.getElementById("pilatesVisits").value || null;
    const groupVisits = document.getElementById("groupVisits").value || null;
    const description = document.getElementById("description").value.trim();
    
    if (!name || !membershipType || !duration || isNaN(price)) {
        alert("Please fill all required fields!");
        return;
    }
    
    fetchWithCsrf("/api/membership-packages", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: name,
            membershipType: membershipType,
            duration: duration,
            price: price,
            pilatesVisits: pilatesVisits ? parseInt(pilatesVisits) : null,
            groupPersonalVisits: groupVisits ? parseInt(groupVisits) : null,
            unlimitedOpengym: membershipType.includes("OPENGYM"),
            description: description
        })
    })
    .then(response => {
        if (!response.ok) throw new Error("Package not saved!");
        return response.json();
    })
    .then(data => {
        bootstrap.Modal.getInstance(document.getElementById("addPackageModal")).hide();
        document.getElementById("addPackageForm").reset();
        loadPackages();
        showMessage("Package created successfully!", "success");
    })
    .catch(error => {
        console.error("Error:", error);
        showMessage("Error creating package: " + error.message, "danger");
    });
});

// Assign membership to athlete
document.getElementById("assignMembershipBtn").addEventListener("click", function () {
    const athleteId = document.getElementById("athleteSelect").value;
    const packageId = document.getElementById("packageSelect").value;
    const startDate = document.getElementById("startDate").value;
    
    if (!athleteId || !packageId || !startDate) {
        showMessage("Please select athlete, package, and start date!", "warning");
        return;
    }
    
    fetchWithCsrf(`/api/memberships/assign`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            userId: athleteId,
            packageId: packageId,
            startDate: startDate
        })
    })
    .then(response => {
        if (!response.ok) throw new Error("Membership not assigned!");
        return response.json();
    })
    .then(data => {
        document.getElementById("athleteSelect").value = "";
        document.getElementById("packageSelect").value = "";
        setDefaultStartDate();
        showMessage("Membership assigned successfully!", "success");
    })
    .catch(error => {
        console.error("Error:", error);
        showMessage("Error assigning membership: " + error.message, "danger");
    });
});

function deletePackage(packageId) {
    if (!confirm("Are you sure you want to delete this package?")) return;
    
    fetchWithCsrf(`/api/membership-packages/${packageId}`, {
        method: "DELETE"
    })
    .then(response => {
        if (!response.ok) throw new Error("Package not deleted!");
        loadPackages();
        showMessage("Package deleted successfully!", "success");
    })
    .catch(error => {
        console.error("Error:", error);
        showMessage("Error deleting package: " + error.message, "danger");
    });
}

function showMessage(message, type) {
    const messageDiv = document.getElementById("assignmentMessage");
    messageDiv.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>`;
}
