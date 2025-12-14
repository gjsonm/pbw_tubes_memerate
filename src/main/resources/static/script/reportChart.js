document.addEventListener("DOMContentLoaded", () => {


    const ctx = document.getElementById("reportChart");
    // ini let biar bisa di ganti kalau ada perubahan
    let chart = new Chart(ctx, {
        type: "bar",
        data: {
            labels: [],
            datasets: [
                {
                    label: "Upvotes",
                    data: [], // asalnya kosong
                    backgroundColor: "#FF6384",
                },
                {
                    label: "Comments",
                    data: [],// asalnya kosong
                    backgroundColor: "#36A2EB",
                }
            ]
        },
        options: {
            animation: false, // matiin animasi soalnya tar ganmbarnya kepotong

            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Total Count'
                    }
                }
            },
            plugins: {
                title: {
                    display: true,
                    text: 'Top 10 Most Upvoted Memes of All Time'
                }
            }
        }
    });

    fetch("api/report")
        .then(res => {
            return res.json();
        })
        .then(data => {
            // cek datanya ada atau engga
            if (data.length === 0) {
                console.log("No report data available.");
                return;
            }

            // update label (judul meme)
            chart.data.labels = data.map(d => d.title);

            // update DATA yang di render
            chart.data.datasets[0].data = data.map(d => d.upvoteCount);
            chart.data.datasets[1].data = data.map(d => d.commentCount);

            chart.update();
        })
        .catch(error => {
            console.error('Error fetching report data:', error);
            document.getElementById("reportChart").innerText = "Gagal memuat meme report data.";
        });
});

fetch("api/report")
    .then(res => res.json())
    .then(data => {
        chart.data.labels = data.map(d => d.title);
        chart.data.datasets[0].data = data.map(d => d.upvoteCount);
        chart.update();
    })
    .catch(error => {
        console.error('Error fetching report data:', error);
    });


function download_pdf() {
    //ambil containernya
    const element = document.getElementById("chart");

    // konfigurasi gambar biar bisa masuk ke pdf
    const opt = {
        margin: 10,
        filename: 'Meme_Report.pdf',
        image: { type: 'jpeg', quality: 0.98 },
        html2canvas: { scale: 2 },
        jsPDF: { unit: 'mm', format: 'a4', orientation: 'landscape' }
    };

    // generate pdf
    html2pdf().set(opt).from(element).save();
}