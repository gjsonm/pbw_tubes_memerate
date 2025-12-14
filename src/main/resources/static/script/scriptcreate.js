const dropArea = document.getElementById('media-upload-area');
const selectButton = document.getElementById('select-button');

// --- INI BUAT HENTIIN DEFAULTNYA BROWSER ---
function preventDefaults(e) {
    e.preventDefault();
    e.stopPropagation();
}

['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
    dropArea.addEventListener(eventName, preventDefaults, false);
});

function highlight(e) {
    dropArea.classList.add('highlight');
}

function unhighlight(e) {
    dropArea.classList.remove('highlight');
}

['dragenter', 'dragover'].forEach(eventName => {
    dropArea.addEventListener(eventName, highlight, false);
});

['dragleave', 'drop'].forEach(eventName => {
    dropArea.addEventListener(eventName, unhighlight, false);
});

dropArea.addEventListener('drop', handleDrop, false);

function handleDrop(e) {
    let dt = e.dataTransfer;
    let files = dt.files;

    handleFiles(files);
}

selectButton.addEventListener('click', () => {
    const fileInput = document.createElement('input');
    fileInput.type = 'file';
    fileInput.accept = 'image/*,video/*';
    fileInput.multiple = true;

    fileInput.addEventListener('change', (e) => {
        handleFiles(e.target.files);
    });

    fileInput.click();
});

function handleFiles(files) {
    if (files.length === 0) {
        return;
    }

    const file = files[0]; 
    if (file.type.startsWith('image/')) {
        previewImage(file);
    } else {
        console.log("File is not a supported image format for immediate preview.");
    }
    
    uploadFiles(files);
}


function previewImage(file) {
    dropArea.innerHTML = ''; 
    
    const reader = new FileReader();

    reader.onload = function(e) {
        const img = document.createElement('img');
        
        img.src = e.target.result; 

        img.classList.add('uploaded-preview'); 
        
        dropArea.appendChild(img);
    };

    reader.readAsDataURL(file);
}

function uploadFiles(files) {
    const url = '/api/upload'; // TEMPAT API
    const formData = new FormData();

    for (let i = 0; i < files.length; i++) {
        formData.append('media[]', files[i]);
    }

    // fetch api meng-send data
    fetch(url, {
        method: 'POST',
        body: formData,
    })
    .then(response => {
        if (response.ok) {
            console.log('Upload successful!');
        } else {
            console.error('Upload failed:', response.statusText);
        }
    })
    .catch(error => {
        console.error('Error during upload:', error);
    });
}