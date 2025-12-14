document.addEventListener("DOMContentLoaded", () => {
    const ctx = document.getElementById("reportChart");
    if (!ctx) return;


    let chart = new Chart(ctx, {
        type: "bar",
        data: {
            labels: [],
            datasets: [
                {
                    label: "Upvotes",
                    data: [], //awalnya kosong dulu
                    backgroundColor: "#FF6384",
                },
                {
                    label: "Comments",
                    data: [],
                    backgroundColor: "#36A2EB",
                }
            ]
        },
        options: {
            animation: false, //matiin animasi biar kalo mau convert ke pdf kan kek di screenshot trus biar kecapture, tadi gagal disitu 
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true }
            }
        }
    });

    fetch("/api/report")
        .then(res => res.json())
        .then(data => {
            if (data.length === 0) {
                console.log("No report data available.");
                return;
            }

            //generate chartnya
            if (chart) {
                chart.data.labels = data.map(d => d.title); //judul si chartnya
                chart.data.datasets[0].data = data.map(d => d.upvoteCount); //bar pertama jumlah vote 
                chart.data.datasets[1].data = data.map(d => d.commentCount); //bar kedua jumlah komennya
                chart.update();
            }
        })
        .catch(error => {
            console.error('Error fetching report data:', error);
        });
});

function download_pdf() {
    const chartContainer = document.getElementById("chart");
    const canvas = document.getElementById("reportChart");
    const exportBtn = document.querySelector(".export-button");

    if (!canvas) {
        alert("Chart belum dimuat!");
        return;
    }

    //hide dulu buttonnya biar ga ikut ke pdf wkkw
    if (exportBtn) exportBtn.style.display = 'none';

    // ukuran containernya di jadiin fixed kek tadinya misalnya brp vh jadi brp px biar pas di print tetap sama si formatnya
    const originalHeight = chartContainer.offsetHeight;
    chartContainer.style.height = originalHeight + "px";

    //convert ccanvasnya ke img png (kalo pake jpeg tar jadi item)
    const imgData = canvas.toDataURL("image/png", 1.0);
    const img = document.createElement("img");
    img.src = imgData;

    //atur img biar ukurannya pas ga kepotong
    img.style.width = "100%";
    img.style.maxWidth = "100%";
    img.style.height = "auto";
    img.style.display = "block";

    //swap gambar sama canvas
    canvas.style.display = "none";
    canvas.parentNode.insertBefore(img, canvas);

    // konfigurasi library html to pdf 
    const opt = {
        margin: [15, 15, 15, 15],
        filename: 'Laporan_Meme.pdf',
        image: { type: 'png', quality: 0.98 },
        html2canvas: {
            scale: 2,  //initeh skala nya 2x ukuran asli jadi lebih tajem
            useCORS: true, // ini tuh kalo gambar diambil dari web lain, kita ambilnya dari cdn buat generate chart tea 
            scrollY: 0 // biar pas "screenshot" gambar mulai dari paling atas
        },
        jsPDF: { unit: 'mm', format: 'a4', orientation: 'landscape' }
    };

    html2pdf()
        .set(opt)
        .from(chartContainer)
        .save() //ini biar nge download langsung pas di pencet 
        .then(() => {
            //reset ke kondisi awal (pake canvas, show button, tinggi ga fixed)
            img.remove();
            canvas.style.display = "block";
            if (exportBtn) exportBtn.style.display = "block";
            chartContainer.style.height = "auto";
        })
        .catch(err => {
            //kalo gagal export
            console.error("Gagal export:", err);
            //reset ke kondisi awal (pake canvas, show button, tinggi ga fixed)

            img.remove();
            canvas.style.display = "block";
            if (exportBtn) exportBtn.style.display = "block";
            chartContainer.style.height = "auto";
        });
}