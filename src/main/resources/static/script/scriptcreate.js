// Jujur aing kurang ngerti ini aowkaokwoaok, di generate sm gemini

// Get the DOM element for the drop area
const dropArea = document.getElementById('media-upload-area');
const selectButton = document.getElementById('select-button');

// --- 1. Prevent Default Browser Behavior ---
// This is crucial for both dragover and drop events.
function preventDefaults(e) {
    e.preventDefault();
    e.stopPropagation();
}

['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
    dropArea.addEventListener(eventName, preventDefaults, false);
});

// --- 2. Handle Visual Feedback (Styling) ---

// Optional: Add a CSS class for visual feedback when dragging over
function highlight(e) {
    // Add a class that changes the border/background (you'll define this in create.css)
    dropArea.classList.add('highlight');
}

function unhighlight(e) {
    // Remove the class when the drag leaves or drop occurs
    dropArea.classList.remove('highlight');
}

['dragenter', 'dragover'].forEach(eventName => {
    dropArea.addEventListener(eventName, highlight, false);
});

['dragleave', 'drop'].forEach(eventName => {
    dropArea.addEventListener(eventName, unhighlight, false);
});

// --- 3. Handle the File Drop ---
dropArea.addEventListener('drop', handleDrop, false);

function handleDrop(e) {
    // Get the files from the drop event
    let dt = e.dataTransfer;
    let files = dt.files;

    handleFiles(files);
}

// --- 4. Handle File Selection from Button ---
// Make sure the "Select from computer" button works too

selectButton.addEventListener('click', () => {
    // Create a hidden file input element dynamically
    const fileInput = document.createElement('input');
    fileInput.type = 'file';
    fileInput.accept = 'image/*,video/*'; // Restrict to image and video files
    fileInput.multiple = true; // Allow multiple file selection

    // When files are selected via the dialog, handle them
    fileInput.addEventListener('change', (e) => {
        handleFiles(e.target.files);
    });

    // Trigger the file selection dialog
    fileInput.click();
});

// --- 5. Process and Upload the Files ---
function handleFiles(files) {
    if (files.length === 0) {
        return;
    }

    // You can now choose to only preview the first file, or iterate to preview all.
    // For simplicity, we'll preview the first file for now:
    const file = files[0]; 

    // Check if the file is an image (we'll ignore video preview for now, as it's more complex)
    if (file.type.startsWith('image/')) {
        previewImage(file);
    } else {
        // Handle non-image files (e.g., videos) if necessary
        console.log("File is not a supported image format for immediate preview.");
    }
    
    // Continue with the upload process
    uploadFiles(files);
}

// --- 6. Create the Preview Function ---

function previewImage(file) {
    // 1. Clear the previous content of the drop area
    dropArea.innerHTML = ''; 
    
    // 2. Create the FileReader instance
    const reader = new FileReader();

    // 3. Define what happens when the file is successfully read
    reader.onload = function(e) {
        // Create a new <img> element
        const img = document.createElement('img');
        
        // Set the image source to the data URL provided by the reader
        img.src = e.target.result; 
        
        // Add a class for styling (e.g., to make it fit nicely)
        img.classList.add('uploaded-preview'); 
        
        // Append the new image to the drop area
        dropArea.appendChild(img);
    };

    // 4. Start reading the file as a Data URL (base64 string)
    reader.readAsDataURL(file);
}

// Example of the upload function
function uploadFiles(files) {
    const url = '/api/upload'; // **Your backend upload endpoint**
    const formData = new FormData();

    for (let i = 0; i < files.length; i++) {
        // Append all files to the FormData object
        formData.append('media[]', files[i]);
    }

    // Use the fetch API to send the data
    fetch(url, {
        method: 'POST',
        body: formData,
    })
    .then(response => {
        if (response.ok) {
            console.log('Upload successful!');
            // You can now update the UI to show the uploaded image/video
        } else {
            console.error('Upload failed:', response.statusText);
        }
    })
    .catch(error => {
        console.error('Error during upload:', error);
    });
}