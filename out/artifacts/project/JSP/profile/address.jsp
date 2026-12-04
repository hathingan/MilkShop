<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Sổ địa chỉ</title>

    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link
      href="https://fonts.googleapis.com/css2?family=Baloo+2:wght@600;700&family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap"
      rel="stylesheet"
    />
    <jsp:include page="../header-footer/head-assets.jsp" />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/address.css"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/profile/profile-sidebar.css"
    />
  </head>
  <body>
    <jsp:include page="../header-footer/header.jsp" />

    <div class="profile-page">
      <div class="profile-wrapper">
        <jsp:include page="_sidebar.jsp">
          <jsp:param name="active" value="address" />
        </jsp:include>

        <section class="address-content">
          <div class="address-card">
            <h1>Danh sách địa chỉ nhận hàng</h1>

            <c:if test="${not empty formError}">
              <div class="address-alert">${formError}</div>
            </c:if>

            <c:choose>
              <c:when test="${not empty addresses}">
                <c:forEach var="address" items="${addresses}">
                  <article class="address-item">
                    <div class="address-line-top">
                      <p class="receiver">
                        ${address.receiverName}
                        <span class="receiver-phone">${address.phoneNumber}</span>
                      </p>
                      <button
                        type="button"
                        class="address-edit-btn"
                        data-id="${address.id}"
                        data-name="${fn:escapeXml(address.receiverName)}"
                        data-phone="${fn:escapeXml(address.phoneNumber)}"
                        data-province="${fn:escapeXml(address.province)}"
                        data-district="${fn:escapeXml(address.district)}"
                        data-ward="${fn:escapeXml(address.ward)}"
                        data-street="${fn:escapeXml(address.streetAddress)}"
                        data-default-address="${address.defaultAddress}"
                      >
                        <i class="fa-solid fa-pen"></i>
                        <span>Sửa</span>
                      </button>
                    </div>

                    <p class="address-detail">
                      ${address.streetAddress}, ${address.ward},
                      ${address.district}, ${address.province}
                    </p>

                    <c:if test="${address.defaultAddress}">
                      <span class="default-chip">Địa chỉ mặc định</span>
                    </c:if>
                    <c:if test="${not address.defaultAddress}">
                      <form
                        method="post"
                        action="${pageContext.request.contextPath}/ca-nhan/dia-chi"
                        class="default-action-form"
                      >
                        <input type="hidden" name="action" value="make-default" />
                        <input type="hidden" name="addressId" value="${address.id}" />
                        <input type="hidden" name="returnTo" value="${returnTo}" />
                        <button type="submit" class="make-default-btn">
                          Chọn làm mặc định
                        </button>
                      </form>
                    </c:if>
                  </article>
                </c:forEach>
              </c:when>
              <c:otherwise>
                <p class="empty-address">
                  Bạn chưa thêm địa chỉ nào. Nhấn "Thêm địa chỉ mới" để bắt đầu.
                </p>
              </c:otherwise>
            </c:choose>

            <button class="add-address-btn" id="openAddressModal" type="button">
              <i class="fa-solid fa-plus"></i>
              <span>Thêm địa chỉ mới</span>
            </button>
          </div>
        </section>
      </div>
    </div>

    <div class="modal-backdrop" id="addressModal" aria-hidden="true">
      <div
        class="address-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modalAddressTitle"
      >
        <div class="modal-header">
          <h2 id="modalAddressTitle">Địa chỉ nhận hàng mới</h2>
          <button
            type="button"
            class="close-modal"
            id="closeAddressModal"
            aria-label="Đóng"
          >
            <i class="fa-solid fa-xmark"></i>
          </button>
        </div>

        <form
          class="address-form"
          action="${pageContext.request.contextPath}/ca-nhan/dia-chi"
          method="post"
        >
          <input type="hidden" name="addressId" id="addressIdInput" />
          <input type="hidden" name="returnTo" value="${returnTo}" />
          <h3>Thông tin nhận hàng</h3>
          <label class="field-wrap">
            <span>Họ và tên <strong>*</strong></span>
            <input type="text" name="fullName" id="fullNameInput" />
          </label>
          <label class="field-wrap">
            <span>Số điện thoại <strong>*</strong></span>

            <input
                    type="tel"
                    name="phone"
                    id="phoneInput"
                    value="${fn:escapeXml(formPhone)}"
                    inputmode="tel"
                    autocomplete="tel"
                    aria-describedby="phoneError"
            />

            <small
                    id="phoneError"
                    class="phone-error"
                    role="alert"
                    aria-live="polite"
            ></small>
          </label>
          <label class="field-wrap select-field">
            <span>Tỉnh/Thành <strong>*</strong></span>
            <select id="provinceSelect">
              <option value="">Chọn tỉnh/thành</option>
            </select>
            <input type="hidden" name="province" id="provinceInput" />
          </label>

          <label class="field-wrap select-field">
            <span>Quận/Huyện <strong>*</strong></span>
            <select id="districtSelect" disabled>
              <option value="">Chọn quận/huyện</option>
            </select>
            <input type="hidden" name="district" id="districtInput" />
          </label>

          <label class="field-wrap select-field">
            <span>Phường/Xã <strong>*</strong></span>
            <select id="wardSelect" disabled>
              <option value="">Chọn phường/xã</option>
            </select>
            <input type="hidden" name="ward" id="wardInput" />
          </label>

          <label class="field-wrap">
            <span>Số nhà, tên đường <strong>*</strong></span>
            <input type="text" name="streetAddress" id="streetInput" />
          </label>
          <div class="default-row">
            <span>Đặt làm địa chỉ mặc định</span>
            <button
              type="button"
              class="toggle-off"
              id="defaultToggle"
              aria-label="Đặt làm mặc định"
              aria-pressed="false"
            ></button>
            <input type="hidden" name="isDefault" id="isDefaultInput" value="false" />
          </div>

          <button type="submit" class="submit-address">
            Xác nhận địa chỉ nhận hàng mới
          </button>
        </form>
      </div>
    </div>

    <jsp:include page="../header-footer/footer.jsp" />

    <script>
      (function () {
        const autoOpenCreate = ${autoOpenAddressModal ? "true" : "false"};
        const modal = document.getElementById("addressModal");
        const form = document.querySelector(".address-form");
        const modalTitle = document.getElementById("modalAddressTitle");
        const submitBtn = document.querySelector(".submit-address");
        const openBtn = document.getElementById("openAddressModal");
        const closeBtn = document.getElementById("closeAddressModal");
        const addressIdInput = document.getElementById("addressIdInput");
        const fullNameInput = document.getElementById("fullNameInput");
        const phoneInput = document.getElementById("phoneInput");
        const phoneError = document.getElementById("phoneError");

        // Xóa lỗi khi người dùng chỉnh sửa số điện thoại
        phoneInput.addEventListener("input", function () {
          clearPhoneError();
        });

// Kiểm tra trước khi gửi biểu mẫu
        form.addEventListener("submit", function (e) {
          const normalizedPhone = normalizeVietnamPhone(phoneInput.value);

          if (!normalizedPhone) {
            e.preventDefault();

            showPhoneError("Vui lòng nhập số điện thoại.");
            phoneInput.focus();
            return;
          }

          if (!isValidVietnamPhone(normalizedPhone)) {
            e.preventDefault();

            showPhoneError(
                    "Số điện thoại không hợp lệ. Vui lòng nhập số di động Việt Nam gồm 10 chữ số."
            );

            phoneInput.focus();
            return;
          }

          // Gửi số điện thoại theo định dạng chuẩn
          phoneInput.value = normalizedPhone;
          clearPhoneError();
        });
        const streetInput = document.getElementById("streetInput");
        const toggle = document.getElementById("defaultToggle");
        const toggleInput = document.getElementById("isDefaultInput");
        const editButtons = document.querySelectorAll(".address-edit-btn");

        const fieldController = createFieldStateController(form);
        const locationService = createLocationService(fieldController.update);

        // Chuẩn hóa số điện thoại về định dạng bắt đầu bằng 0
        function normalizeVietnamPhone(value) {
          let phone = (value || "").trim().replace(/[\s().-]/g, "");

          if (phone.startsWith("+84")) {
            phone = "0" + phone.substring(3);
          } else if (phone.startsWith("84") && phone.length === 11) {
            phone = "0" + phone.substring(2);
          }

          return phone;
        }

// Kiểm tra định dạng số di động Việt Nam
        function isValidVietnamPhone(value) {
          const phone = normalizeVietnamPhone(value);

          const pattern =
                  /^(?:03[2-9]\d{7}|05[25689]\d{7}|07(?:0|[6-9])\d{7}|08[1-9]\d{7}|09\d{8})$/;

          return pattern.test(phone);
        }

// Hiển thị lỗi bên dưới trường nhập
        function showPhoneError(message) {
          phoneError.textContent = message;
          phoneError.classList.add("show");
          phoneInput.setAttribute("aria-invalid", "true");
        }

// Xóa thông báo lỗi
        function clearPhoneError() {
          phoneError.textContent = "";
          phoneError.classList.remove("show");
          phoneInput.removeAttribute("aria-invalid");
        }

        locationService.init();

        if (openBtn) {
          openBtn.addEventListener("click", function () {
            openModal("create");
          });
        }

        if (autoOpenCreate) {
          openModal("create");
        }

        Array.from(editButtons).forEach(function (btn) {
          btn.addEventListener("click", function () {
            openModal("edit", btn.dataset);
          });
        });

        if (closeBtn) {
          closeBtn.addEventListener("click", closeModal);
        }
        modal.addEventListener("click", function (e) {
          if (e.target === modal) {
            closeModal();
          }
        });

        if (toggle) {
          toggle.addEventListener("click", function () {
            setToggle(!toggle.classList.contains("is-on"));
          });
        }

        function openModal(mode, dataset) {
          prepareForm(mode);
          modal.classList.add("is-open");
          modal.setAttribute("aria-hidden", "false");
          if (mode === "edit" && dataset) {
            populateForm(dataset).catch(function (err) {
              console.error("Không thể tải dữ liệu địa chỉ", err);
            });
          }
        }

        function closeModal() {
          modal.classList.remove("is-open");
          modal.setAttribute("aria-hidden", "true");
        }

        function prepareForm(mode) {
          form.reset();
          locationService.resetSelections();
          addressIdInput.value = "";
          setToggle(false);
          if (mode === "edit") {
            modalTitle.textContent = "Cập nhật địa chỉ";
            submitBtn.textContent = "Cập nhật địa chỉ";
          } else {
            modalTitle.textContent = "Địa chỉ nhận hàng mới";
            submitBtn.textContent = "Xác nhận địa chỉ nhận hàng mới";
          }
          fieldController.refresh();
        }

        async function populateForm(dataset) {
          fullNameInput.value = dataset.name || "";
          phoneInput.value = dataset.phone || "";
          streetInput.value = dataset.street || "";
          addressIdInput.value = dataset.id || "";
          setToggle(dataset.defaultAddress === "true");
          fieldController.update(fullNameInput);
          fieldController.update(phoneInput);
          fieldController.update(streetInput);
          await locationService.applyLocation({
            province: dataset.province,
            district: dataset.district,
            ward: dataset.ward
          });
        }



        function setToggle(isOn) {
          if (!toggle || !toggleInput) return;
          toggle.classList.toggle("is-on", isOn);
          toggle.setAttribute("aria-pressed", String(isOn));
          toggleInput.value = isOn ? "true" : "false";
        }

        function createFieldStateController(form) {
          const controls = Array.from(
            form.querySelectorAll(".field-wrap input:not([type='hidden']), .field-wrap select")
          );
          function update(control) {
            if (!control) return;
            const wrap = control.closest(".field-wrap");
            if (!wrap) return;
            const hasValue = Boolean(control.value && control.value.trim());
            if (hasValue) {
              wrap.classList.add("has-value");
            } else {
              wrap.classList.remove("has-value");
            }
          }
          controls.forEach(function (control) {
            control.addEventListener("focus", function () {
              const wrap = control.closest(".field-wrap");
              if (wrap) wrap.classList.add("has-value");
            });
            control.addEventListener("blur", function () {
              update(control);
            });
            control.addEventListener("input", function () {
              update(control);
            });
            control.addEventListener("change", function () {
              update(control);
            });
            update(control);
          });
          return {
            update,
            refresh: function () {
              controls.forEach(update);
            }
          };
        }

        function createLocationService(updateFieldState) {
          const API_BASE = "https://provinces.open-api.vn/api/";
          const provinceSelect = document.getElementById("provinceSelect");
          const districtSelect = document.getElementById("districtSelect");
          const wardSelect = document.getElementById("wardSelect");
          const provinceInput = document.getElementById("provinceInput");
          const districtInput = document.getElementById("districtInput");
          const wardInput = document.getElementById("wardInput");
          const districtCache = new Map();
          const wardCache = new Map();
          let provincesPromise;

          function fetchJson(url) {
            return fetch(url).then(function (res) {
              if (!res.ok) {
                throw new Error("Request failed: " + url);
              }
              return res.json();
            });
          }

          function init() {
            if (!provincesPromise) {
              provincesPromise = fetchJson(API_BASE + "?depth=1")
                .then(function (data) {
                  fillSelect(provinceSelect, data, "Chọn tỉnh/thành");
                  updateFieldState(provinceSelect);
                })
                .catch(function () {
                  provinceSelect.innerHTML =
                    '<option value="">Không thể tải dữ liệu tỉnh/thành</option>';
                });
            }
            return provincesPromise;
          }

          provinceSelect.addEventListener("change", function () {
            provinceInput.value = getSelectedText(provinceSelect);
            updateFieldState(provinceSelect);
            populateDistricts(provinceSelect.value).catch(function (err) {
              console.error(err);
            });
          });

          districtSelect.addEventListener("change", function () {
            districtInput.value = getSelectedText(districtSelect);
            updateFieldState(districtSelect);
            populateWards(districtSelect.value).catch(function (err) {
              console.error(err);
            });
          });

          wardSelect.addEventListener("change", function () {
            wardInput.value = getSelectedText(wardSelect);
            updateFieldState(wardSelect);
          });

          function resetSelections() {
            provinceSelect.value = "";
            districtSelect.value = "";
            wardSelect.value = "";
            districtSelect.disabled = true;
            wardSelect.disabled = true;
            provinceInput.value = "";
            districtInput.value = "";
            wardInput.value = "";
            fillSelect(districtSelect, [], "Chọn quận/huyện");
            fillSelect(wardSelect, [], "Chọn phường/xã");
            updateFieldState(provinceSelect);
            updateFieldState(districtSelect);
            updateFieldState(wardSelect);
          }

          async function populateDistricts(provinceCode, districtName, wardName) {
            fillSelect(districtSelect, [], "Chọn quận/huyện");
            fillSelect(wardSelect, [], "Chọn phường/xã");
            districtInput.value = "";
            wardInput.value = "";
            districtSelect.disabled = !provinceCode;
            wardSelect.disabled = true;
            updateFieldState(districtSelect);
            updateFieldState(wardSelect);
            if (!provinceCode) {
              return null;
            }

            const districts = await getDistricts(provinceCode);
            fillSelect(districtSelect, districts, "Chọn quận/huyện");
            districtSelect.disabled = false;

            let selectedDistrictCode = null;
            if (districtName) {
              selectedDistrictCode = selectOptionByName(districtSelect, districtName);
            }
            if (selectedDistrictCode) {
              districtInput.value = getSelectedText(districtSelect);
              updateFieldState(districtSelect);
              await populateWards(selectedDistrictCode, wardName);
            }
            return selectedDistrictCode;
          }

          async function populateWards(districtCode, wardName) {
            fillSelect(wardSelect, [], "Chọn phường/xã");
            wardInput.value = "";
            wardSelect.disabled = !districtCode;
            updateFieldState(wardSelect);
            if (!districtCode) {
              return;
            }

            const wards = await getWards(districtCode);
            fillSelect(wardSelect, wards, "Chọn phường/xã");
            wardSelect.disabled = false;

            if (wardName) {
              selectOptionByName(wardSelect, wardName);
            }
            wardInput.value = getSelectedText(wardSelect);
            updateFieldState(wardSelect);
          }

          function fillSelect(select, options, placeholder) {
            const fragment = document.createDocumentFragment();
            const placeholderOption = document.createElement("option");
            placeholderOption.value = "";
            placeholderOption.textContent = placeholder;
            fragment.appendChild(placeholderOption);
            (options || []).forEach(function (item) {
              const option = document.createElement("option");
              option.value = item.code;
              option.textContent = item.name;
              fragment.appendChild(option);
            });
            select.innerHTML = "";
            select.appendChild(fragment);
          }

          function getDistricts(provinceCode) {
            if (districtCache.has(provinceCode)) {
              return Promise.resolve(districtCache.get(provinceCode));
            }
            return fetchJson(API_BASE + "p/" + provinceCode + "?depth=2").then(function (data) {
              const districts = data && data.districts ? data.districts : [];
              districtCache.set(provinceCode, districts);
              return districts;
            });
          }

          function getWards(districtCode) {
            if (wardCache.has(districtCode)) {
              return Promise.resolve(wardCache.get(districtCode));
            }
            return fetchJson(API_BASE + "d/" + districtCode + "?depth=2").then(function (data) {
              const wards = data && data.wards ? data.wards : [];
              wardCache.set(districtCode, wards);
              return wards;
            });
          }

          function getSelectedText(select) {
            if (!select.value) {
              return "";
            }
            const option = select.options[select.selectedIndex];
            return option ? option.textContent : "";
          }

          function selectOptionByName(select, name) {
            if (!name) return null;
            const target = normalizeLocationLabel(name);
            if (!target) return null;
            for (const option of select.options) {
              if (!option.value) continue;
              const normalizedOption = normalizeLocationLabel(option.textContent);
              if (!normalizedOption) continue;
              if (
                normalizedOption === target ||
                normalizedOption.includes(target) ||
                target.includes(normalizedOption)
              ) {
                select.value = option.value;
                return option.value;
              }
            }
            return null;
          }

          function normalizeLocationLabel(text) {
            if (!text) return "";
            return text
              .normalize("NFD")
              .replace(/[\u0300-\u036f]/g, "")
              .toLowerCase()
              .replace(/tp\.?/g, "thanh pho")
              .replace(/\b(thanh pho|quan|huyen|thi xa|thi tran|phuong|xa|tinh)\b/g, "")
              .replace(/[^a-z0-9]/g, " ")
              .replace(/\s+/g, " ")
              .trim();
          }

          async function applyLocation(location) {
            await init();
            if (!location || !location.province) {
              resetSelections();
              return;
            }
            const provinceCode = selectOptionByName(provinceSelect, location.province);
            provinceInput.value = getSelectedText(provinceSelect);
            updateFieldState(provinceSelect);
            if (!provinceCode) {
              provinceSelect.value = "";
              provinceInput.value = "";
              updateFieldState(provinceSelect);
              await populateDistricts(null);
              return;
            }
            await populateDistricts(provinceCode, location.district, location.ward);
          }

          return {
            init,
            resetSelections,
            applyLocation
          };
        }
      })();
    </script>
  </body>
</html>
