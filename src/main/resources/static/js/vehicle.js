     (function () {
    const REFRESH_INTERVAL_MS = 15000;
    const grid = document.getElementById('vehicleGrid');
    const lastRefreshedEl = document.getElementById('lastRefreshed');

    function pillClass(status) {
        return 'vehicle-pill ' + status;
    }

    function renderCard(v) {
        const updatedTime = v.lastUpdated ? new Date(v.lastUpdated).toLocaleTimeString() : '--';
        return (
            '<div class="col-md-4" id="card-' + v.locality + '">' +
                '<div class="card p-3">' +
                    '<div class="d-flex justify-content-between align-items-start">' +
                        '<h6 class="fw-bold mb-1">' + v.locality + '</h6>' +
                        '<span class="' + pillClass(v.status) + '">' + v.status + '</span>' +
                    '</div>' +
                    '<p class="small text-muted mb-0">Vehicle: ' + v.vehicleCode + '</p>' +
                    '<p class="small text-muted mb-0">Updated: ' + updatedTime + '</p>' +
                '</div>' +
            '</div>'
        );
    }

    async function refresh() {
        try {
            const response = await fetch('/api/vehicle/status');
            if (!response.ok) return;
            const statuses = await response.json();

            if (grid) {
                grid.innerHTML = statuses.map(renderCard).join('');
            }
            if (lastRefreshedEl) {
                lastRefreshedEl.textContent = 'Updated ' + new Date().toLocaleTimeString();
            }
        } catch (err) {
            if (lastRefreshedEl) {
                lastRefreshedEl.textContent = 'Offline - retrying...';
            }
        }
    }

    if (grid) {
        refresh();
        setInterval(refresh, REFRESH_INTERVAL_MS);
    }
})();