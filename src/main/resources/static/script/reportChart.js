document.addEventListener("DOMContentLoaded", async () => {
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
          data: [], // asalnya kosong
          backgroundColor: "#36A2EB",
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      scales: {
        y: {
          beginAtZero: true,
          title: {
            display: true,
            text: "Total Count",
          },
        },
      },
      plugins: {
        title: {
          display: true,
          text: "Top 10 Most Upvoted Memes of All Time",
        },
      },
    },
  });

  await fetch("api/report")
    .then((res) => {
      return res.json();
    })
    .then(async (data) => {
      // cek datanya ada atau engga
      if (data.length === 0) {
        console.log("No report data available.");
        return;
      }

      // update label (judul meme)
      chart.data.labels = data.map((d) => d.title);

      // update DATA yang di render
      chart.data.datasets[0].data = data.map((d) => d.upvoteCount);
      chart.data.datasets[1].data = data.map((d) => d.commentCount);

      await chart.update();
    })
    .catch((error) => {
      console.error("Error fetching report data:", error);
      document.getElementById("reportChart").innerText =
        "Gagal memuat meme report data.";
    });
});

async function download_pdf() {
  document.querySelector(".export-button").style.visibility = "hidden";
  const navbar = document.querySelector(".navbar");
  const sidebar = document.querySelector(".sidebar-left");

  navbar.style.display = "none";
  sidebar.style.display = "none";

  const pdf = document.getElementById("main-content");

  const options = {
    filename: "Report.pdf",
    margin: 0,
    image: { type: "jpeg", quality: 0.98 },
    html2canvas: { scale: 2, scrollY: 0 },
    jsPDF: {
      unit: "px",
      format: [pdf.scrollWidth, pdf.scrollHeight],
      orientation: "portrait",
    },
  };

  await html2pdf().set(options).from(pdf).save("Report");

  navbar.style.display = "";
  sidebar.style.display = "";

  document.querySelector(".export-button").style.visibility = "visible";
}
