document.addEventListener("DOMContentLoaded", () => {

    const ctx = document.getElementById("reportChart");

    new Chart(ctx, {
        type: "bar",
        data: {
            //label tempat nyimpen judul atau "owner" sebuah value
            labels: ["Meme Bahlil", "Meme Monyet", "Meme Bowo", "Meme Kucing", "Meme Swiper", "Meme Anime", "Meme CSS", "Meme Java", "Meme JS", "Meme HTML"],
            datasets: [ //dataset tempat nyimpen value upvote, downvote, atau comment
                {
                    label: "Upvotes",
                    data: [12, 19, 3, 5, 50, 3, 8, 5, 22, 3],
                    backgroundColor: "red",
                },
                // {
                //     label: "Downvotes",
                //     data: [5, 3, 8, 2, 13, 9, 1],
                //     backgroundColor: "rgba(54, 162, 235, 0.5)",
                // }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false
        }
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


function download_pdf(){
  const pdf = document.getElementById("reportChart");
  html2pdf().from(pdf).save("Report");
}