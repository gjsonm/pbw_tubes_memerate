console.log("HELO")
document.addEventListener("DOMContentLoaded", () => {


    document.querySelector(".ri-add-box-line")
        .addEventListener("click", () => {
            document.getElementById("uploadModal").classList.add("show");
        });

    document.querySelector(".closeModal")
        .addEventListener("click", () => {
            document.getElementById("uploadModal").classList.remove("show");
        });

    document.getElementById("uploadModal")
        .addEventListener("click", (e)=>{
            if(e.target.id === "uploadModal") e.target.classList.remove("show");
        });
    document.querySelector(".ri-add-box-line")
        .addEventListener("click", () => {
            console.log("tombol diclickk");
        });
    document.querySelector(".ri-add-box-line")
        .addEventListener("click", () => {
            let modal = document.getElementById("uploadModal");
            modal.classList.add("show");
            console.log("Class applied =  ", modal.classList);
        });

    const dropArea = document.getElementById("dropArea");
    const fileInput = document.getElementById("fileInput");
    const preview = document.getElementById("preview");

// klik area = buka file
    dropArea.addEventListener("click", ()=> fileInput.click());

// input
    fileInput.addEventListener("change", handleFile);

// drag
    dropArea.addEventListener("dragover", (e)=>{
        e.preventDefault();
        dropArea.classList.add("dragover");
    });

    dropArea.addEventListener("dragleave", ()=>{
        dropArea.classList.remove("dragover");
    });

    dropArea.addEventListener("drop", (e)=>{
        e.preventDefault();
        dropArea.classList.remove("dragover");
        handleFile(e.dataTransfer); // file hasil drop
    });

    function handleFile(source){
        let file = source.files[0];
        if(!file) return;

        preview.innerHTML = ""; // reset

        let url = URL.createObjectURL(file);

        if(file.type.startsWith("image")){
            preview.innerHTML = `<img src="${url}" />`;
        } else if(file.type.startsWith("video")){
            preview.innerHTML = `<video src="${url}" controls></video>`;
        }
    }

    // toggle dropdown
    document.addEventListener("click", (e)=>{
        const dropdown = document.querySelector(".dropdown");

        // jika tombol dropdown diklik
        if(e.target.closest(".dropdown-btn")){
            dropdown.classList.toggle("show");
        } else {
            dropdown.classList.remove("show"); // klik luar → tutup
        }
    });

// ganti tulisan button sama yang di pilih
    const dropdownBtn = document.querySelector(".dropdown-btn");
    const dropdownItems = document.querySelectorAll(".dropdown-content a");

    dropdownItems.forEach(item => {
        item.addEventListener("click", (e) => {
            e.preventDefault();
            dropdownBtn.childNodes[0].textContent = item.textContent + " "; // ganti label
            document.querySelector(".dropdown").classList.remove("show");   // tutup dropdown
        });
    });
// tag
    const tagInput = document.getElementById("tagInput");
    const addTagBtn = document.getElementById("addTagBtn");
    const tagList = document.getElementById("tagList");
    let tags = [];

// tambah tag ketika tombol "+"
    addTagBtn.addEventListener("click", addTag);
// tekan Enter juga bisa
    tagInput.addEventListener("keypress", (e)=>{
        if(e.key === "Enter") {
            e.preventDefault();
            addTag();
        }
    });

    function addTag(){
        let value = tagInput.value.trim();
        if(value === "" || tags.includes(value)) return;

        tags.push(value);
        renderTags();
        tagInput.value = ""; // reset input
    }

// render tag ke UI
    function renderTags(){
        tagList.innerHTML = "";
        tags.forEach(tag=>{
            let chip = document.createElement("div");
            chip.classList.add("tag-item");
            chip.innerHTML = `${tag} <i class="ri-close-line"></i>`;

            chip.querySelector("i").addEventListener("click", ()=>{
                tags = tags.filter(t => t !== tag);
                renderTags();
            });

            tagList.appendChild(chip);
        });
    }

});
