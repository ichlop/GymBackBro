// Load and display membership information for the logged-in athlete
document.addEventListener("DOMContentLoaded", function() {
    loadAthleteMembership();
});

function loadAthleteMembership() {
    fetch("/api/memberships/current")
        .then(response => {
            if (response.status === 404) {
                showNoMembership();
                return null;
            }
            if (!response.ok) throw new Error("Failed to fetch membership");
            return response.json();
        })
        .then(memberships => {
            if (!memberships) return;
            // Handle both single object and array
            const list = Array.isArray(memberships) ? memberships : [memberships];
            displayMembershipStatus(list);
        })
        .catch(error => {
            console.error("Error loading membership:", error);
            showNoMembership();
        });
}

function displayMembershipStatus(memberships) {
    const statusDiv = document.getElementById("membershipStatus");
    const noMembershipDiv = document.getElementById("noMembershipWarning");
    const detailsDiv = document.getElementById("membershipDetails");
    
    noMembershipDiv.style.display = "none";
    
    let detailsHtml = '';
    const today = new Date();
    
    memberships.forEach((membership, index) => {
        if (index > 0) {
            detailsHtml += '<div style="margin: 10px 0; border-top: 1px solid rgba(255,255,255,0.3);"></div>';
        }
        
        const packageName = membership.membershipPackage.name;
        detailsHtml += `<div style="margin-bottom: 8px; font-weight: bold; font-size: 0.95rem;">${packageName}</div>`;
        
        if (membership.remainingPilatesVisits !== null) {
            const visitColor = membership.remainingPilatesVisits === 0 ? '#FFB3B3' : 'white';
            detailsHtml += `<div style="margin: 4px 0; color: ${visitColor};">Pilates: <strong>${membership.remainingPilatesVisits}</strong></div>`;
        }
        
        if (membership.remainingGroupVisits !== null) {
            const visitColor = membership.remainingGroupVisits === 0 ? '#FFB3B3' : 'white';
            detailsHtml += `<div style="margin: 4px 0; color: ${visitColor};">Group: <strong>${membership.remainingGroupVisits}</strong></div>`;
        }
        
        if (membership.membershipPackage.unlimitedOpengym) {
            detailsHtml += `<div style="margin: 4px 0; color: white;">OpenGym: <strong>Unlimited</strong></div>`;
        }
        
        const endDate = new Date(membership.endDate);
        const daysLeft = Math.floor((endDate - today) / (1000 * 60 * 60 * 24));
        
        let statusText;
        let statusColor;
        if (daysLeft <= 0) {
            statusText = 'Expired';
            statusColor = '#FFB3B3';
        } else if (daysLeft <= 7) {
            statusText = `${daysLeft} days left`;
            statusColor = '#FFD700';
        } else {
            statusText = `Until ${endDate.toLocaleDateString('el-GR')}`;
            statusColor = 'white';
        }
        
        detailsHtml += `<div style="margin-top: 6px; font-size: 0.85rem; color: ${statusColor};">${statusText}</div>`;
    });
    
    detailsDiv.innerHTML = detailsHtml;
    statusDiv.style.display = "block";
}

function showNoMembership() {
    const statusDiv = document.getElementById("membershipStatus");
    const noMembershipDiv = document.getElementById("noMembershipWarning");
    
    statusDiv.style.display = "none";
    noMembershipDiv.style.display = "block";
}
