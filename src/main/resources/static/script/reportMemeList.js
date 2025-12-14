document.addEventListener("DOMContentLoaded", () => {
    const listContainer = document.getElementById("meme-list-container");
    const paginationControls = document.getElementById("pagination-controls");
    const ITEMS_PER_PAGE = 5; // Tampilkan 5 meme per halaman
    let currentPage = 1;
    let allMemeData = [];

    // --- Function ngambil data ---
    const fetchMemeData = async () => {
        try {
            const res = await fetch("/api/report"); 
            if (!res.ok) {
                throw new Error(`HTTP error! Status: ${res.status}`);
            }
            allMemeData = await res.json();

            renderMemeList(currentPage);
            renderPaginationControls();
        } catch (error) {
            console.error("Error fetching meme report data:", error);
            listContainer.innerHTML = `<p class="error-message">Gagal memuat data laporan meme. ${error.message}</p>`;
        }
    };

    // --- Function render  ---
    const createMemeElement = (meme, index) => {
        const row = document.createElement('div');
        row.classList.add('row', 'meme');

        // Mengatur warna latar belakang berdasarkan RANK. 1 Gold, 2 Silver, 3 Bronze
        const rank = (currentPage - 1) * ITEMS_PER_PAGE + index + 1;
        if (rank <= 3) {
            row.style.borderLeft = `5px solid ${rank === 1 ? 'gold' : rank === 2 ? 'silver' : '#cd7f32'}`;
        }
        
        const tags = meme.tagsJson ? JSON.parse(meme.tagsJson).map(t => `#${t}`).join(' ') : 'Tidak ada tag';

        row.innerHTML = `
            <div class="rank-badge">${rank}</div>
            <div class="left-section">
                ${meme.mediaType === 'IMAGE' || meme.mediaType === 'GIF' 
                    ? `<img src="${meme.fileUrl}" alt="${meme.title}" class="mini-meme">` 
                    : `<video src="${meme.fileUrl}" controls class="mini-meme"></video>`
                }
                
                <div class="detail-profil">
                    <span class="meme-title">${meme.title}</span>
                    <span class="meme-caption">Kategori: ${meme.categoryName}</span>
                    <span class="meme-username">Diunggah oleh: ${meme.username}</span>
                    <span class="meme-tags">Tags: ${tags}</span>
                </div>
            </div>
            <div class="right-section">
                <div class="upvote-count">
                    <i class="ri-heart-line"></i> ${meme.upvoteCount}
                </div>
            </div>
        `;
        return row;
    };

    const renderMemeList = (page) => {
        listContainer.innerHTML = '';
        const start = (page - 1) * ITEMS_PER_PAGE;
        const end = start + ITEMS_PER_PAGE;
        const memesToDisplay = allMemeData.slice(start, end);

        if (memesToDisplay.length === 0 && allMemeData.length > 0) {
             // Jika halaman terakhir kosong, kembali ke halaman sebelumnya
             currentPage = Math.max(1, currentPage - 1);
             renderMemeList(currentPage);
             return;
        } else if (memesToDisplay.length === 0) {
            listContainer.innerHTML = '<p>Tidak ada meme untuk ditampilkan.</p>';
            return;
        }

        memesToDisplay.forEach((meme, index) => {
            const memeElement = createMemeElement(meme, index);
            listContainer.appendChild(memeElement);
        });
    };
    
    
    // Function pagination
    const renderPaginationControls = () => {
        const totalPages = Math.ceil(allMemeData.length / ITEMS_PER_PAGE);
        paginationControls.innerHTML = '';

        if (totalPages <= 1) return;

        const prevButton = document.createElement('button');
        prevButton.innerText = 'Previous';
        prevButton.disabled = currentPage === 1;
        prevButton.addEventListener('click', () => {
            if (currentPage > 1) {
                currentPage--;
                renderMemeList(currentPage);
                renderPaginationControls();
            }
        });
        paginationControls.appendChild(prevButton);

        // Informasi Halaman
        const pageInfo = document.createElement('span');
        pageInfo.innerText = `Page ${currentPage} of ${totalPages}`;
        paginationControls.appendChild(pageInfo);

        const nextButton = document.createElement('button');
        nextButton.innerText = 'Next';
        nextButton.disabled = currentPage === totalPages;
        nextButton.addEventListener('click', () => {
            if (currentPage < totalPages) {
                currentPage++;
                renderMemeList(currentPage);
                renderPaginationControls();
            }
        });
        paginationControls.appendChild(nextButton);
    };

    fetchMemeData();
});