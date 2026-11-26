// Function to show alerts
function showAlert(message, type = 'info') {
    // Create alert element
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.role = 'alert';
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    `;
    
    // Insert at top of page
    const container = document.querySelector('.container');
    container.insertBefore(alertDiv, container.firstChild);
    
    // Auto-remove after 3 seconds
    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}

// Form toggle handlers
document.getElementById("toggleFormBtn").addEventListener("click", function() {
    document.getElementById("athleteForm").classList.remove("hidden");
    document.getElementById("athleteList").classList.add("hidden");
});

document.getElementById("cancelBtn").addEventListener("click", function() {
    document.getElementById("athleteForm").classList.add("hidden");
    document.getElementById("athleteList").classList.remove("hidden");
});

// Form submission handler
document.getElementById("addAthleteForm").addEventListener("submit", function(event) {
    event.preventDefault();

    const athlete = {
        username: document.getElementById("athleteUsername").value,
        password: document.getElementById("athletePassword").value,
        fullName: document.getElementById("athleteFullName").value,
        email: document.getElementById("athleteEmail").value,
        role: document.getElementById("athleteRole").value
    };

    console.log("Submitting athlete:", athlete);

    fetchWithCsrf("/users/add", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(athlete)
    })
    .then(response => {
        console.log("Response status:", response.status);
        console.log("Response headers:", response.headers);
        
        // Handle both JSON and text responses
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            return response.json().then(data => ({ status: response.status, data: data, isJson: true }));
        } else {
            return response.text().then(text => ({ status: response.status, data: text, isJson: false }));
        }
    })
    .then(result => {
        console.log("Response result:", result);
        
        // Check if it's an error response
        if (result.status >= 400) {
            let errorMsg = result.isJson ? result.data.message : result.data;
            showAlert(errorMsg || 'Error adding athlete', 'danger');
            return;
        }
        
        // Check for success
        const responseText = result.isJson ? JSON.stringify(result.data) : result.data;
        if (responseText.includes("successfully") || result.status === 200) {
            showAlert('Athlete added successfully!', 'success');
            document.getElementById("addAthleteForm").reset();
            document.getElementById("athleteForm").classList.add("hidden");
            document.getElementById("athleteList").classList.remove("hidden");
            // Refresh table immediately
            fetchAthletes();
        } else if (responseText.includes("already")) {
            showAlert(responseText, 'danger');
        } else {
            showAlert('Error: ' + responseText, 'danger');
        }
    })
    .catch(error => {
        console.error("Error:", error);
        showAlert('Error adding athlete: ' + error.message, 'danger');
    });
});

// Load membership packages first
let membershipPackages = [];

function loadMembershipPackages() {
    fetch("/api/membership-packages/active")
        .then(response => {
            if (!response.ok) throw new Error("Failed to fetch packages");
            return response.json();
        })
        .then(packages => {
            membershipPackages = packages;
            console.log("Loaded packages:", packages);
            if (packages.length === 0) {
                console.warn("No packages found! Go to /admin/init-data to create packages");
            }
        })
        .catch(error => {
            console.error("Error loading packages:", error);
            membershipPackages = [];
        });
}

// Fetch and display all athletes
function fetchAthletes() {
    fetch("/users")
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to fetch users");
            }
            return response.json();
        })
        .then(data => {
            const tbody = document.getElementById("athleteTableBody");
            tbody.innerHTML = "";
            if (!data || data.length === 0) {
                tbody.innerHTML = `<tr><td colspan="8" class="text-center">No athletes found</td></tr>`;
                return;
            }
            data.forEach(athlete => {
                const row = document.createElement("tr");
                row.setAttribute('data-athlete-id', athlete.id);
                row.innerHTML = `
                    <td>${athlete.fullName}</td>
                    <td>${athlete.email}</td>
                    <td>${athlete.username}</td>
                    <td>
                        <select class="form-control" onchange="updateRole('${athlete.username}', this)">
                            <option value="ATHLETE" ${athlete.role === 'ATHLETE' ? 'selected' : ''}>ATHLETE</option>
                            <option value="ADMIN" ${athlete.role === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                        </select>
                    </td>
                    <td>
                        <button class="btn btn-sm btn-info" onclick="openMembershipModal(${athlete.id}, '${athlete.fullName}')">
                            Assign
                        </button>
                    </td>
                    <td id="visits-${athlete.id}">
                        <span class="small text-muted">Loading...</span>
                    </td>
                    <td>
                        <button class="btn btn-sm btn-warning" onclick="openEditAthleteModal(${athlete.id})">
                            Edit
                        </button>
                    </td>
                    <td><button class="delete-btn" onclick="deleteAthlete('${athlete.username}', this)">X</button></td>
                `;
                tbody.appendChild(row);
                
                // Load membership info for this athlete
                loadMembershipInfo(athlete.id);
            });
        })
        .catch(error => console.error("Error fetching athletes:", error));
}

// Load membership info and display remaining visits for all memberships
function loadMembershipInfo(athleteId) {
    // Add cache-busting parameter
    const cacheBuster = new Date().getTime();
    fetch(`/api/memberships/user/${athleteId}?_=${cacheBuster}`)
        .then(response => {
            if (response.status === 404) {
                // No membership
                document.getElementById(`visits-${athleteId}`).innerHTML = 
                    '<span class="badge bg-danger">No Membership</span>';
                return null;
            }
            if (!response.ok) throw new Error("Failed to fetch membership");
            
            // Check if response is an array (multiple memberships) or single object
            return response.json().then(data => {
                console.log(`Raw response for athlete ${athleteId}:`, data);
                
                if (Array.isArray(data)) {
                    console.log(`  -> Found ${data.length} membership(s)`);
                    return data;
                } else if (data && typeof data === 'object') {
                    console.log(`  -> Found single membership, wrapping as array`);
                    return [data];
                } else {
                    console.log(`  -> No valid membership data`);
                    return [];
                }
            });
        })
        .then(memberships => {
            if (!memberships || memberships.length === 0) {
                document.getElementById(`visits-${athleteId}`).innerHTML = 
                    '<span class="text-danger small">No Membership</span>';
                return;
            }
            
            const visitsCell = document.getElementById(`visits-${athleteId}`);
            let visitsHtml = '';
            const today = new Date();
            
            memberships.forEach((membership, index) => {
                if (index > 0) visitsHtml += '<hr class="my-1">';
                
                let type = '';
                if (membership.remainingPilatesVisits !== null && membership.remainingGroupVisits !== null && membership.membershipPackage.unlimitedOpengym) {
                    type = 'Pilates + Group + OpenGym';
                } else if (membership.remainingPilatesVisits !== null && membership.membershipPackage.unlimitedOpengym) {
                    type = 'Pilates + OpenGym';
                } else if (membership.remainingGroupVisits !== null && membership.membershipPackage.unlimitedOpengym) {
                    type = 'Group + OpenGym';
                } else if (membership.remainingPilatesVisits !== null && membership.remainingGroupVisits !== null) {
                    type = 'Pilates + Group';
                } else if (membership.remainingPilatesVisits !== null) {
                    type = 'Pilates';
                } else if (membership.remainingGroupVisits !== null) {
                    type = 'Group';
                } else if (membership.membershipPackage.unlimitedOpengym) {
                    type = 'OpenGym';
                } else {
                    type = 'Package';
                }
                
                visitsHtml += `<div class="small"><strong>${type}</strong></div>`;
                
                let visits = [];
                if (membership.remainingPilatesVisits !== null) visits.push(`Pilates: ${membership.remainingPilatesVisits}`);
                if (membership.remainingGroupVisits !== null) visits.push(`Group: ${membership.remainingGroupVisits}`);
                if (membership.membershipPackage.unlimitedOpengym) visits.push('OpenGym: Unlimited');
                if (visits.length > 0) visitsHtml += `<div class="small text-muted">${visits.join(' | ')}</div>`;
                
                const endDate = new Date(membership.endDate);
                const daysLeft = Math.floor((endDate - today) / (1000 * 60 * 60 * 24));
                const status = daysLeft < 0 ? 'Expired' : daysLeft <= 7 ? `${daysLeft}d left` : 'Active';
                const statusClass = daysLeft < 0 ? 'text-danger' : daysLeft <= 7 ? 'text-warning' : 'text-success';
                visitsHtml += `<div class="small ${statusClass}">${endDate.toLocaleDateString()} (${status})</div>`;
            });
            
            visitsCell.innerHTML = visitsHtml;
        })
        .catch(error => {
            console.error("Error loading membership info:", error);
            document.getElementById(`visits-${athleteId}`).innerHTML = 
                '<span class="small text-danger">Error</span>';
        });
}

// Delete athlete with modal confirmation
function deleteAthlete(username, button) {
    // Create a nice confirmation modal
    const deleteModal = document.createElement('div');
    deleteModal.className = 'modal fade';
    deleteModal.setAttribute('tabindex', '-1');
    deleteModal.innerHTML = `
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header bg-danger text-white">
                    <h5 class="modal-title">Delete Athlete</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <p>Are you sure you want to delete <strong>${username}</strong>?</p>
                    <p class="text-muted">This action cannot be undone.</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="button" class="btn btn-danger" id="confirmDeleteBtn">Delete</button>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(deleteModal);
    const modal = new bootstrap.Modal(deleteModal);
    modal.show();
    
    document.getElementById('confirmDeleteBtn').onclick = function() {
        fetchWithCsrf(`/users/delete/${username}`, {
            method: "DELETE"
        })
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to delete user");
            }
            modal.hide();
            deleteModal.remove();
            showAlert('Athlete deleted successfully!', 'success');
            // Refresh table immediately
            setTimeout(() => {
                fetchAthletes();
            }, 500);
        })
        .catch(error => {
            console.error("Error deleting athlete:", error);
            showAlert('Error deleting athlete', 'danger');
            modal.hide();
            deleteModal.remove();
        });
    };
}

// Update athlete role
function updateRole(username, selectElement) {
    const newRole = selectElement.value;
    const oldRole = selectElement.options[selectElement.options.length > 1 ? 
                    (selectElement.selectedIndex === 0 ? 1 : 0) : 0].value;

    fetchWithCsrf(`/users/updateRole/${username}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ role: newRole })
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Failed to update user role");
        }
        showAlert(`Role updated to ${newRole} successfully!`, 'success');
    })
    .catch(error => {
        console.error("Error updating role:", error);
        showAlert('Error updating role. Please try again.', 'danger');
        // Revert selection
        selectElement.value = oldRole;
    });
}

// Membership modal functions - support 3 specific membership types
function openMembershipModal(athleteId, athleteName) {
    const modal = document.createElement('div');
    modal.className = 'modal fade';
    modal.setAttribute('tabindex', '-1');
    modal.id = 'membershipModal';
    
    // Define the 3 membership types we want to display
    const membershipTypes = [
        { name: 'Pilates', key: 'pilates' },
        { name: 'Group Personal', key: 'group' },
        { name: 'Open Gym', key: 'opengym' }
    ];
    
    // Find packages matching each type
    const pilatesPackage = membershipPackages.find(pkg => 
        pkg.name && pkg.name.toLowerCase().includes('pilates') && 
        !pkg.name.toLowerCase().includes('group') && 
        !pkg.name.toLowerCase().includes('gym')
    );
    
    const groupPackage = membershipPackages.find(pkg => 
        pkg.name && pkg.name.toLowerCase().includes('group') && 
        !pkg.name.toLowerCase().includes('pilates') && 
        !pkg.name.toLowerCase().includes('gym')
    );
    
    const gymPackage = membershipPackages.find(pkg => 
        pkg.name && pkg.name.toLowerCase().includes('gym') && 
        !pkg.name.toLowerCase().includes('pilates') && 
        !pkg.name.toLowerCase().includes('group')
    );
    
    const packages = [
        { type: 'Pilates', emoji: '🤸', pkg: pilatesPackage },
        { type: 'Group Personal', emoji: '👥', pkg: groupPackage },
        { type: 'Open Gym', emoji: '🏋️', pkg: gymPackage }
    ];
    
    let packagesHtml = '';
    let warningHtml = '';
    let hasAllPackages = packages.every(p => p.pkg);
    
    if (!hasAllPackages) {
        warningHtml = `<div class="alert alert-warning" role="alert">
            <strong>⚠️ Not all package types available!</strong><br>
            Please go to <a href="/admin/init-data" class="alert-link">/admin/init-data</a> to create Pilates, Group Personal, and Open Gym packages.
        </div>`;
    }
    
    // Build package options for dropdown
    let packageOptionsHtml = '<option value="">-- Select Package --</option>';
    packages.forEach(item => {
        if (item.pkg) {
            packageOptionsHtml += `<option value="${item.pkg.id}" data-name="${item.type}" data-pilates="${item.pkg.pilatesVisits || 0}" data-group="${item.pkg.groupPersonalVisits || 0}">${item.type}</option>`;
        }
    });
    
    modal.innerHTML = `
        <div class="modal-dialog modal-dialog-centered" style="max-width: 550px;">
            <div class="modal-content" style="border: 1px solid #ddd; box-shadow: 0 2px 10px rgba(0,0,0,0.12);">
                <div class="modal-header" style="background-color: #3b5998; color: white; border: none; padding: 18px 24px;">
                    <h5 class="modal-title" style="font-size: 18px; font-weight: 600;">Assign Membership - ${athleteName}</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body" style="padding: 28px;">
                    ${warningHtml}
                    
                    <!-- Package Selection -->
                    <div style="margin-bottom: 24px;">
                        <label style="font-size: 14px; font-weight: 600; display: block; margin-bottom: 10px; color: #333;">1. Select Package Type</label>
                        <select id="packageSelect" class="form-control" required style="font-size: 14px; border: 1px solid #ccc; padding: 10px;">
                            ${packageOptionsHtml}
                        </select>
                    </div>
                    
                    <!-- Visits Selection (appears after package selection) -->
                    <div id="visitsSection" style="display: none; margin-bottom: 24px;">
                        <label style="font-size: 14px; font-weight: 600; display: block; margin-bottom: 10px; color: #333;">2. Number of Visits</label>
                        <select id="visitsSelect" class="form-control" required style="font-size: 14px; border: 1px solid #ccc; padding: 10px;">
                            <option value="">-- Select Visits --</option>
                            <option value="4">4 Visits</option>
                            <option value="8">8 Visits</option>
                            <option value="12">12 Visits</option>
                        </select>
                    </div>
                    
                    <!-- Duration Selection -->
                    <div style="margin-bottom: 24px;">
                        <label style="font-size: 14px; font-weight: 600; display: block; margin-bottom: 10px; color: #333;">3. Duration (Months)</label>
                        <select id="membershipDuration" class="form-control" required style="font-size: 14px; border: 1px solid #ccc; padding: 10px;">
                            <option value="">-- Select Duration --</option>
                            <option value="1">1 Month</option>
                            <option value="3">3 Months</option>
                            <option value="6">6 Months</option>
                            <option value="12">12 Months</option>
                        </select>
                    </div>
                    
                    <!-- Start Date -->
                    <div style="margin-bottom: 24px;">
                        <label style="font-size: 14px; font-weight: 600; display: block; margin-bottom: 10px; color: #333;">4. Start Date</label>
                        <input type="date" id="membershipStartDate" class="form-control" required style="font-size: 14px; border: 1px solid #ccc; padding: 10px;">
                    </div>
                    
                    <!-- Manual Price Input -->
                    <div style="margin-bottom: 24px;">
                        <label style="font-size: 14px; font-weight: 600; display: block; margin-bottom: 10px; color: #333;">5. Price (Manual Entry)</label>
                        <input type="number" id="manualPrice" class="form-control" step="0.01" min="0" placeholder="Enter price in €" style="font-size: 14px; border: 1px solid #ccc; padding: 10px;">
                    </div>
                    
                    <!-- Summary -->
                    <div id="selectedSummary" style="display: none; padding: 18px; background-color: #f0f7f0; border: 1px solid #d0e8d0; border-radius: 5px; margin-top: 24px;">
                        <p style="font-size: 13px; font-weight: 600; color: #333; margin-bottom: 12px;">Summary</p>
                        <div id="summaryList" style="font-size: 13px; color: #333; margin-bottom: 10px;"></div>
                        <div id="totalPrice" style="color: #0066cc; font-weight: 600; font-size: 14px; padding-top: 10px; border-top: 1px solid #d0e8d0; margin-top: 10px;"></div>
                    </div>
                </div>
                <div class="modal-footer" style="border-top: 1px solid #e0e0e0; padding: 16px; background-color: #f8f8f8;">
                    <button type="button" class="btn btn-light" data-bs-dismiss="modal" style="color: #333; border-color: #ccc;">Cancel</button>
                    <button type="button" class="btn btn-primary" id="assignMembershipBtn" style="background-color: #3b5998; border-color: #3b5998;">Assign Membership</button>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
    const bootstrapModal = new bootstrap.Modal(modal);
    
    // Set default date to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById("membershipStartDate").value = today;
    
    // Package dropdown change - show/hide visits section
    const packageSelect = document.getElementById('packageSelect');
    const visitsSection = document.getElementById('visitsSection');
    const visitsSelect = document.getElementById('visitsSelect');
    
    packageSelect.addEventListener('change', function() {
        if (this.value) {
            visitsSection.style.display = 'block';
            updateSummary();
        } else {
            visitsSection.style.display = 'none';
            document.getElementById('selectedSummary').style.display = 'none';
        }
    });
    
    // Update summary on any change
    function updateSummary() {
        const packageId = document.getElementById('packageSelect').value;
        const visits = document.getElementById('visitsSelect').value;
        const duration = document.getElementById('membershipDuration').value;
        const price = document.getElementById('manualPrice').value;
        
        if (packageId && visits && duration && price) {
            const selectedOption = packageSelect.options[packageSelect.selectedIndex];
            const packageName = selectedOption.text;
            
            const totalVisits = parseInt(visits) * parseInt(duration);
            const summaryDiv = document.getElementById('selectedSummary');
            const summaryList = document.getElementById('summaryList');
            const totalPriceDiv = document.getElementById('totalPrice');
            
            let html = `
                <div style="margin: 6px 0;"><strong>${packageName}</strong></div>
                <div style="margin: 4px 0; color: #666;">Visits: ${visits} × ${duration} months = <strong>${totalVisits}</strong> total visits</div>
                <div style="margin: 4px 0; color: #666;">Start Date: <strong>${document.getElementById('membershipStartDate').value}</strong></div>
            `;
            
            summaryList.innerHTML = html;
            totalPriceDiv.innerHTML = `<strong>Total Cost: €${parseFloat(price).toFixed(2)}</strong>`;
            summaryDiv.style.display = 'block';
        }
    }
    
    // Add listeners for all fields
    visitsSelect.addEventListener('change', updateSummary);
    document.getElementById('membershipDuration').addEventListener('change', updateSummary);
    document.getElementById('manualPrice').addEventListener('change', updateSummary);
    document.getElementById('membershipStartDate').addEventListener('change', updateSummary);
    
    // Handle assign button
    const assignBtn = document.getElementById("assignMembershipBtn");
    if (assignBtn) {
        assignBtn.addEventListener('click', function() {
            const packageId = document.getElementById('packageSelect').value;
            const visits = document.getElementById('visitsSelect').value;
            const duration = document.getElementById('membershipDuration').value;
            const startDate = document.getElementById('membershipStartDate').value;
            const price = document.getElementById('manualPrice').value;
            
            if (!packageId || !visits || !duration || !startDate || !price) {
                showAlert("Please fill all fields!", "warning");
                return;
            }
            
            assignSingleMembership(athleteId, parseInt(packageId), parseInt(visits), parseInt(duration), startDate, parseFloat(price), bootstrapModal, modal);
        });
    }
    
    bootstrapModal.show();
    
    // Clean up modal from DOM when hidden
    modal.addEventListener('hidden.bs.modal', function() {
        modal.remove();
    });
}

// NEW: Single membership assignment with payment recording
function assignSingleMembership(athleteId, packageId, visits, durationMonths, startDate, price, modal, modalElement) {
    console.log(`Assigning: packageId=${packageId}, visits=${visits}, duration=${durationMonths}, price=${price}`);
    
    // Step 1: Assign membership
    fetchWithCsrf("/api/memberships/assign", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            userId: athleteId,
            packageId: packageId,
            startDate: startDate,
            durationMonths: durationMonths
        })
    })
    .then(response => {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error("Failed to assign membership: " + text);
            });
        }
        return response.json();
    })
    .then(data => {
        console.log(`✓ Membership assigned:`, data);
        
        // Step 2: Record payment
        return fetchWithCsrf("/api/payments/record", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                userId: athleteId,
                membershipId: data.membership.id,
                amount: price,
                paymentDate: new Date().toISOString().split('T')[0],
                description: `Membership for ${visits} visits × ${durationMonths} months`
            })
        });
    })
    .then(response => {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error("Failed to record payment: " + text);
            });
        }
        return response.json();
    })
    .then(data => {
        console.log(`✓ Payment recorded:`, data);
        modal.hide();
        showAlert("Membership assigned and payment recorded successfully!", "success");
        
        // Refresh data
        setTimeout(() => {
            loadMembershipInfo(athleteId);
        }, 500);
    })
    .catch(error => {
        console.error(`✗ Error:`, error);
        showAlert(`Error: ${error.message}`, "danger");
    });
}

function assignMultipleMemberships(athleteId, packageIds, startDate, durationMonths, modal, modalElement) {
    // Assign each package sequentially
    let completed = 0;
    let failed = 0;
    let assignedPackages = [];
    
    const assignNext = (index) => {
        if (index >= packageIds.length) {
            // All done - close modal
            modal.hide();
            
            if (failed === 0) {
                showAlert(`Successfully assigned ${completed} package(s) to the athlete for ${durationMonths} month(s)!`, "success");
            } else {
                showAlert(`Assigned ${completed} package(s), but ${failed} failed.`, "warning");
            }
            
            // Refresh data immediately
            console.log("All assignments complete. Refreshing data...");
            
            // Wait for modal animation to complete, then refresh
            setTimeout(() => {
                console.log("Forcing refresh of membership data...");
                // First, refresh just this athlete's membership info
                loadMembershipInfo(athleteId);
            }, 500);
            
            return;
        }
        
        const packageId = packageIds[index];
        console.log(`Assigning package ${index + 1}/${packageIds.length}: packageId=${packageId}`);
        
        fetchWithCsrf("/api/memberships/assign", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                userId: athleteId,
                packageId: packageId,
                startDate: startDate,
                durationMonths: durationMonths
            })
        })
        .then(response => {
            if (!response.ok) {
                return response.text().then(text => {
                    throw new Error("Failed to assign membership: " + text);
                });
            }
            return response.json();
        })
        .then(data => {
            completed++;
            assignedPackages.push(data.membership);
            console.log(`✓ Package ${index + 1}/${packageIds.length} assigned successfully:`, data);
            
            // Small delay between assignments to avoid database conflicts
            setTimeout(() => {
                assignNext(index + 1);
            }, 300);
        })
        .catch(error => {
            console.error(`✗ Error assigning package ${index + 1}:`, packageId, error);
            failed++;
            showAlert(`Error assigning package ${index + 1}: ${error.message}`, "warning");
            
            // Continue despite error
            setTimeout(() => {
                assignNext(index + 1);
            }, 300);
        });
    };
    
    console.log(`Starting assignment of ${packageIds.length} packages...`);
    assignNext(0);
}

// Edit athlete modal functions
let editAthleteModalInstance;

function openEditAthleteModal(athleteId) {
    console.log("Opening edit modal for athlete:", athleteId);
    document.getElementById("editAthleteAlert").innerHTML = "";
    document.getElementById("editAthleteForm").reset();

    fetch(`/users/${athleteId}`)
        .then(response => {
            console.log("Fetch response status:", response.status);
            if (!response.ok) {
                return response.text().then(text => {
                    throw new Error(`Failed to fetch athlete details: HTTP ${response.status} - ${text}`);
                });
            }
            return response.json();
        })
        .then(athlete => {
            console.log("Athlete data loaded:", athlete);
            document.getElementById("editAthleteId").value = athlete.id;
            document.getElementById("editAthleteFullName").value = athlete.fullName;
            document.getElementById("editAthleteEmail").value = athlete.email;
            document.getElementById("editAthleteUsername").value = athlete.username;
            document.getElementById("editAthleteRole").value = athlete.role;
            document.getElementById("editAthletePassword").value = "";

            console.log("Form populated with athlete data");

            if (!editAthleteModalInstance) {
                editAthleteModalInstance = new bootstrap.Modal(document.getElementById("editAthleteModal"));
            }
            editAthleteModalInstance.show();
        })
        .catch(error => {
            console.error("Error fetching athlete:", error);
            document.getElementById("editAthleteAlert").innerHTML =
                `<div class="alert alert-danger">Error loading athlete details: ${error.message}</div>`;
            showAlert("Error loading athlete details", "danger");
        });
}

document.getElementById("saveEditAthleteBtn").addEventListener("click", function() {
    const id = document.getElementById("editAthleteId").value;
    const fullName = document.getElementById("editAthleteFullName").value.trim();
    const email = document.getElementById("editAthleteEmail").value.trim();
    const username = document.getElementById("editAthleteUsername").value.trim();
    const role = document.getElementById("editAthleteRole").value;
    const password = document.getElementById("editAthletePassword").value;
    
    console.log("Edit Athlete - Sending update:", {
        id: id,
        fullName: fullName,
        email: email,
        username: username,
        role: role,
        hasPassword: !!password
    });

    if (!fullName || !email || !username) {
        console.warn("Validation failed: missing required fields");
        document.getElementById("editAthleteAlert").innerHTML =
            `<div class="alert alert-warning">Please fill all required fields.</div>`;
        return;
    }

    const payload = {
        fullName: fullName,
        email: email,
        username: username,
        role: role,
        password: password
    };

    console.log("Sending PUT request to /users/" + id);
    fetchWithCsrf(`/users/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    })
    .then(response => {
        console.log("Response status:", response.status, response.statusText);
        
        if (!response.ok) {
            console.error("Response not OK:", response.status);
            return response.text().then(text => {
                console.error("Error response body:", text);
                throw new Error(`HTTP ${response.status}: ${text}`);
            });
        }
        
        return response.json().then(data => {
            console.log("Successfully received response:", data);
            return data;
        });
    })
    .then(data => {
        console.log("Update successful! User data:", data);
        editAthleteModalInstance.hide();
        showAlert("Athlete updated successfully!", "success");
        
        // Refresh the athletes list
        setTimeout(() => {
            console.log("Refreshing athletes list...");
            fetchAthletes();
        }, 500);
    })
    .catch(error => {
        console.error("Error updating athlete:", error);
        const errorMsg = error.message || "Unknown error";
        document.getElementById("editAthleteAlert").innerHTML =
            `<div class="alert alert-danger">Error updating athlete: ${errorMsg}</div>`;
    });
});

// Debug function: Check all memberships for an athlete
window.debugMemberships = function(athleteId) {
    console.log(`\n📋 DEBUG MEMBERSHIPS FOR ATHLETE ${athleteId}\n`);
    
    // First check normal endpoint
    console.log("1️⃣  Checking /api/memberships/user/" + athleteId);
    fetch(`/api/memberships/user/${athleteId}?_=${Date.now()}`)
        .then(r => r.json())
        .then(data => {
            console.log("Result from /api/memberships/user/:", data);
            console.log("Count:", Array.isArray(data) ? data.length : 1);
        });
    
    // Then check debug endpoint
    setTimeout(() => {
        console.log("\n2️⃣  Checking /api/memberships/user/" + athleteId + "/debug");
        fetch(`/api/memberships/user/${athleteId}/debug?_=${Date.now()}`)
            .then(r => r.json())
            .then(data => {
                console.log("Result from /api/memberships/user/.../debug:", data);
                console.log("Total memberships in DB:", data.totalMemberships);
                if (data.memberships) {
                    console.table(data.memberships);
                }
            });
    }, 500);
};

// Initial load
loadMembershipPackages();
fetchAthletes();
