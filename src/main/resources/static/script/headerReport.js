function Filter(periode) {
  if (periode === "monthly") {
    // panggil fungsi sortMonthly()
  } else {
    // panggil fungsi sortAllTime()
  }
}

const displaySelect = document.getElementById("displaySelect");
const optionList = document.getElementById("optionList");
const options = document.querySelectorAll(".option-item");
const realValue = document.getElementById("realValue");

displaySelect.addEventListener("click", () => {
  optionList.classList.toggle("hidden");
});

options.forEach((option) => {
  option.addEventListener("click", function () {
    const text = this.innerText;
    const value = this.getAttribute("data-value");

    displaySelect.innerText = text;
    realValue.value = value;
    optionList.classList.add("hidden");
    Filter(value);
  });
});

document.addEventListener("click", (e) => {
  if (!displaySelect.contains(e.target) && !optionList.contains(e.target)) {
    optionList.classList.add("hidden");
  }
});
