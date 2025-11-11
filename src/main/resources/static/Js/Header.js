document.addEventListener("DOMContentLoaded", function () {
    const userMenuBtn = document.getElementById("userMenuBtn");
    const userMenu = document.getElementById("userMenu");
    const mobileMenuBtn = document.getElementById("mobileMenuBtn");
    const mobileMenu = document.getElementById("mobileMenu");
    const searchBtn = document.querySelector('[data-modal-target="searchModal"]');
    const searchModal = document.getElementById("searchModal");

    // Toggle dropdown user
    if (userMenuBtn && userMenu) {
        console.log("Dropdown button found:", userMenuBtn);
        console.log("Dropdown menu found:", userMenu);

        userMenuBtn.addEventListener("click", (e) => {
            e.stopPropagation();
            console.log("Dropdown button clicked!");
            userMenu.classList.toggle("hidden");
        });

        document.addEventListener("click", (e) => {
            if (!userMenu.contains(e.target) && !userMenuBtn.contains(e.target)) {
                userMenu.classList.add("hidden");
            }
        });
    } else {
        console.warn("userMenuBtn hoặc userMenu không tồn tại!");
    }



    // Toggle mobile menu
    if (mobileMenuBtn) {
        mobileMenuBtn.addEventListener("click", () => {
            mobileMenu.classList.toggle("hidden");
        });
    }

    // Modal search
    if (searchBtn && searchModal) {
        searchBtn.addEventListener("click", () => {
            searchModal.classList.remove("hidden");
        });
    }
});

function closeModal(id) {
    document.getElementById(id).classList.add("hidden");
}