
document.addEventListener("DOMContentLoaded", function () {
    const dashboardData = window.jobPortalDashboard || {};

    const dateElement = document.getElementById("currentDate");

    if (dateElement) {
        dateElement.textContent = new Date().toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        });
    }

    const menuToggle = document.getElementById("menuToggle");
    const sidebar = document.getElementById("sidebar");

    if (menuToggle && sidebar) {
        menuToggle.addEventListener("click", function () {
            sidebar.classList.toggle("sidebar-open");
        });
    }

    const searchInput = document.getElementById("dashboardSearch");

    if (searchInput) {
        searchInput.addEventListener("input", function () {
            const searchValue = searchInput.value.toLowerCase().trim();

            document.querySelectorAll(".searchable-row").forEach(function (row) {
                row.style.display = row.textContent.toLowerCase().includes(searchValue)
                    ? ""
                    : "none";
            });
        });
    }

    if (typeof Chart === "undefined") {
        return;
    }

    Chart.defaults.font.family = 'Inter, "Segoe UI", Arial, sans-serif';
    Chart.defaults.color = "#8993a4";

    const applicationCanvas = document.getElementById("applicationsChart");

    if (applicationCanvas) {
        const labels = dashboardData.applicationLabels || [];
        const values = dashboardData.applicationValues || [];

        new Chart(applicationCanvas, {
            type: "doughnut",
            data: {
                labels: labels,
                datasets: [{
                    data: values,
                    backgroundColor: [
                        "#4169e1",
                        "#31b984",
                        "#f2a64a",
                        "#e76c7a",
                        "#8b65df",
                        "#52b8d5"
                    ],
                    borderWidth: 0,
                    hoverOffset: 7
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: "70%",
                plugins: {
                    legend: {
                        position: "bottom",
                        labels: {
                            usePointStyle: true,
                            pointStyle: "circle",
                            padding: 18,
                            boxWidth: 8,
                            font: {
                                size: 11
                            }
                        }
                    }
                }
            }
        });
    }

    const usersCanvas = document.getElementById("usersChart");

    if (usersCanvas) {
        const labels = dashboardData.userLabels || [];
        const values = dashboardData.userValues || [];

        new Chart(usersCanvas, {
            type: "bar",
            data: {
                labels: labels,
                datasets: [{
                    label: "Users",
                    data: values,
                    backgroundColor: "#4169e1",
                    borderRadius: 7,
                    maxBarThickness: 40
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    x: {
                        grid: {
                            display: false
                        },
                        border: {
                            display: false
                        }
                    },
                    y: {
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        },
                        grid: {
                            color: "#f0f2f7"
                        },
                        border: {
                            display: false
                        }
                    }
                }
            }
        });
    }
});
