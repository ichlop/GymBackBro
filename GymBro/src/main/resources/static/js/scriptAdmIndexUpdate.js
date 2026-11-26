function saveSchedule() {
    const table = document.getElementById("scheduleTable");
    const rows = table.rows;
    let schedule = [];

    for (let i = 1; i < rows.length; i++) {
        const cells = rows[i].cells;
        let hour = cells[0].innerText;
        let entry = {
            hour: hour,
            MON: cells[1].innerText,
            TUE: cells[2].innerText,
            WED: cells[3].innerText,
            THU: cells[4].innerText,
            FRI: cells[5].innerText,
            SAT: cells[6].innerText,
            SUN: cells[7].innerText
        };
        schedule.push(entry);
    }

    fetch('/admin/saveSchedule', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(schedule)
    }).then(response => {
        if (response.ok) {
            alert("Πρόγραμμα αποθηκεύτηκε!");
            window.location.href = "/";
        } else {
            alert("Σφάλμα στην αποθήκευση!");
        }
    });
}
