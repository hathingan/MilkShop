(function () {
    "use strict";

    var topnav = document.currentScript && document.currentScript.previousElementSibling;
    if (!topnav || !topnav.classList.contains("admin-topnav") || topnav.dataset.initialized === "true") return;
    topnav.dataset.initialized = "true";

    var profileToggle = topnav.querySelector("[data-admin-profile-toggle]");
    var profileMenu = topnav.querySelector("[data-admin-profile-menu]");
    var logoutButton = topnav.querySelector("[data-admin-logout]");
    var contextPath = topnav.getAttribute("data-context-path") || window.contextPath || "";

    function closeProfileMenu() {
        if (!profileToggle || !profileMenu) return;
        profileToggle.classList.remove("is-open");
        profileToggle.setAttribute("aria-expanded", "false");
        profileMenu.classList.add("hidden");
    }

    if (profileToggle && profileMenu) {
        profileToggle.addEventListener("click", function (event) {
            event.preventDefault();
            event.stopPropagation();
            var willOpen = profileMenu.classList.contains("hidden");
            closeProfileMenu();
            if (willOpen) {
                profileToggle.classList.add("is-open");
                profileToggle.setAttribute("aria-expanded", "true");
                profileMenu.classList.remove("hidden");
            }
        });
        document.addEventListener("click", function (event) {
            if (!topnav.contains(event.target)) closeProfileMenu();
        });
    }

    if (logoutButton) {
        logoutButton.addEventListener("click", function () {
            closeProfileMenu();
            if (!window.confirm("Bạn có chắc chắn muốn đăng xuất?")) return;
            fetch(contextPath + "/Logout", { method: "POST" })
                .then(function (response) { return response.json(); })
                .then(function (result) {
                    if (!result.success) throw new Error(result.message || "Đăng xuất thất bại");
                    localStorage.clear();
                    sessionStorage.clear();
                    window.location.href = contextPath + "/login";
                })
                .catch(function (error) {
                    window.alert(error.message || "Đăng xuất thất bại. Vui lòng thử lại.");
                });
        });
    }
})();
