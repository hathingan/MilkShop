<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
language="java" %>
<%@ taglib prefix = "c" uri = "http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin - Danh mục &amp; Thương hiệu</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/admin-layout.css?v=20260615-3"
    />
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/CSS/admin/product/admin-product-categories.css"
    />
    <link
      rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
    />
  </head>

  <body>
    <div class="admin-layout">
      <jsp:include page="../_sidebar.jsp">
        <jsp:param name="active" value="products-categories" />
      </jsp:include>

      <section class="main catalog-page">
        <jsp:include page="../_topnav.jsp"/>
        <div class="catalog-container">
          <div class="catalog-grid">

            <!-- ===== QUẢN LÝ THƯƠNG HIỆU ===== -->
            <section class="catalog-panel" data-module="brand">
              <!-- Header: tiêu đề + nút Thêm mới -->
              <header class="catalog-panel__header">
                <h1>Quản lý Thương hiệu</h1>
                <button class="btn btn-primary" type="button" data-action="brand-new">
                  <i class="fa-solid fa-plus"></i>
                  Thêm mới
                </button>
              </header>

              <!-- Form thêm/sửa – ẩn mặc định, hiện khi nhấn Thêm mới hoặc Sửa -->
              <div class="catalog-editor is-hidden" id="brandEditor">
                <div class="catalog-editor__header">
                  <h2 id="brandEditorTitle">Thêm thương hiệu</h2>
                  <button class="ghost-btn" type="button" data-action="brand-cancel">
                    <i class="fa-solid fa-xmark"></i>
                    Đóng
                  </button>
                </div>

                <form class="catalog-form" id="brandForm"
                      method="post"
                      action="${pageContext.request.contextPath}/admin/product-categories">
                  <input type="hidden" id="brandId"     name="brandId"     value="" />
                  <input type="hidden" id="brandAction" name="action"      value="brand-insert" />

                  <label for="brandName">name <span>*</span></label>
                  <input id="brandName"   name="brandName"   type="text" placeholder="Hãng Sữa Abbott" required />

                  <label for="brandSlug">slug</label>
                  <input id="brandSlug"   name="brandSlug"   type="text" placeholder="abbott-milk" />

                  <label for="brandLogo">logo_url</label>
                  <input id="brandLogo"   name="brandLogo"   type="text"
                         placeholder="https://img.tgdd.vn/abbott.png" />

                  <label for="brandOrigin">origin</label>
                  <input id="brandOrigin" name="brandOrigin" type="text"
                         placeholder="Hoa Kỳ, Việt Nam, Nhật Bản..." />
                </form>

                <div class="catalog-actions">
                  <button class="btn btn-blue" type="submit" form="brandForm">
                    <i class="fa-solid fa-floppy-disk"></i> Lưu
                  </button>
                  <button class="btn btn-light" type="button" data-action="brand-cancel">
                    Hủy
                  </button>
                </div>
              </div>

              <!-- Danh sách thương hiệu -->
              <div class="catalog-list-title">
                <h2>Danh sách thương hiệu</h2>
              </div>

              <div class="catalog-table-wrap">
                <table class="catalog-table" aria-label="Danh sách thương hiệu">
                  <thead>
                  <tr>
                    <th>ID</th>
                    <th>Tên</th>
                    <th>Slug</th>
                    <th style="width: 120px;">Logo</th>
                    <th>Xuất xứ</th>
                    <th style="text-align: center;">Thao tác</th>
                  </tr>
                  </thead>
                  <tbody id="brandRows">
                  <c:forEach var="br" items="${brands}">
                    <tr>
                      <td>${br.id}</td>
                      <td><strong>${br.name}</strong></td>
                      <td><code>${br.slug}</code></td>
                      <td>
                        <div class="brand-logo-cell">
                          <img src="${br.logoUrl}" alt="${br.name}">
                        </div>
                      </td>
                      <td>${br.origin}</td>
                      <td class="row-actions" style="text-align: center;">
                        <button type="button" class="row-btn row-btn-edit"
                                onclick="openBrandEdit(${br.id}, '${br.name}', '${br.slug}', '${br.logoUrl}', '${br.origin}')">
                          <i class="fa-solid fa-pen"></i> Sửa
                        </button>
                        <button type="button" class="row-btn row-btn-delete" onclick="deleteBrand(${br.id})">
                          <i class="fa-solid fa-trash"></i> Xóa
                        </button>
                      </td>
                    </tr>
                  </c:forEach>
                  </tbody>
                </table>
              </div>

            </section>

            <!-- ===== QUẢN LÝ DANH MỤC ===== -->
            <section class="catalog-panel" data-module="category">
              <!-- Header: tiêu đề + nút Thêm mới -->
              <header class="catalog-panel__header">
                <h1>Quản lý Danh mục</h1>
                <button class="btn btn-primary" type="button" data-action="category-new">
                  <i class="fa-solid fa-plus"></i>
                  Thêm mới
                </button>
              </header>

              <!-- Form thêm/sửa – ẩn mặc định, hiện khi nhấn Thêm mới hoặc Sửa -->
              <div class="catalog-editor is-hidden" id="categoryEditor">
                <div class="catalog-editor__header">
                  <h2 id="categoryEditorTitle">Thêm danh mục</h2>
                  <button class="ghost-btn" type="button" data-action="category-cancel">
                    <i class="fa-solid fa-xmark"></i>
                    Đóng
                  </button>
                </div>

                <form class="catalog-form" id="categoryForm"
                      method="post"
                      action="${pageContext.request.contextPath}/admin/product-categories">
                  <input type="hidden" id="categoryId"     name="categoryId"     value="" />
                  <input type="hidden" id="categoryAction" name="action"         value="category-insert" />

                  <label for="categoryName">name <span>*</span></label>
                  <input id="categoryName"   name="categoryName"   type="text" placeholder="Sữa bột cho bé" required />

                  <label for="categorySlug">slug</label>
                  <input id="categorySlug"   name="categorySlug"   type="text" placeholder="sua-bot-cho-be" />

                  <label for="categoryParent">parent_id</label>
                  <input id="categoryParent" name="categoryParent" type="number" min="0"
                         placeholder="0 = Gốc (không có cha)" />

                  <label for="categoryIcon">icon_url</label>
                  <input id="categoryIcon"   name="categoryIcon"   type="text"
                         placeholder="https://cdn.tgdd.vn/icon-sua-bot.png" />
                </form>

                <div class="catalog-actions">
                  <button class="btn btn-blue" type="submit" form="categoryForm">
                    <i class="fa-solid fa-floppy-disk"></i> Lưu
                  </button>
                  <button class="btn btn-light" type="button" data-action="category-cancel">
                    Hủy
                  </button>
                </div>
              </div>

              <!-- Danh sách danh mục -->
              <div class="catalog-list-title">
                <h2>Danh sách danh mục</h2>
              </div>

              <div class="catalog-table-wrap">
                <table class="catalog-table" aria-label="Danh sách Danh mục">
                  <thead>
                  <tr>
                    <th>ID</th>
                    <th>Tên</th>
                    <th>Slug</th>
                    <th style="width: 120px;">Icon</th> <!-- Đổi từ Logo thành Icon -->
                    <th>Danh mục cha</th>
                    <th style="text-align: center;">Thao tác</th>
                  </tr>
                  </thead>
                  <tbody id="categoryRows">
                  <c:forEach var="cate" items="${categories}">
                    <tr>
                      <td>${cate.id}</td>
                      <td><strong>${cate.name}</strong></td>
                      <td><code>${cate.slug}</code></td>
                      <td>
                        <div class="brand-logo-cell">
                          <!-- Hiển thị icon dạng ảnh -->
                          <img src="${cate.iconUrl}" alt="${cate.name}">
                        </div>
                      </td>
                      <td>
                        <c:choose>
                          <c:when test="${cate.parentId == 0 || empty cate.parentId}">
                            <span class="badge-goc">Gốc</span>
                          </c:when>
                          <c:otherwise>ID: ${cate.parentId}</c:otherwise>
                        </c:choose>
                      </td>
                      <td class="row-actions" style="text-align: center;">

                        <button type="button" class="row-btn row-btn-edit"
                                onclick="openCategoryEdit(${cate.id}, '${cate.name}', '${cate.slug}', '${cate.parentId}', '${cate.iconUrl}')">
                          <i class="fa-solid fa-pen"></i> Sửa
                        </button>
                        <button type="button" class="row-btn row-btn-delete"
                                onclick="deleteCategory(${cate.id})">
                          <i class="fa-solid fa-trash"></i> Xóa
                        </button>
                      </td>
                    </tr>
                  </c:forEach>
                  </tbody>
                </table>
              </div>
            </section>

          </div>
        </div>
      </section>
    </div>

    <script>
      const brandEditor = document.getElementById("brandEditor");
      const categoryEditor = document.getElementById("categoryEditor");

      function slugify(text) {
        return text.normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/đ/g, "d").replace(/Đ/g, "D")
                .toLowerCase().trim().replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "");
      }

      // --- Brand Actions ---
      function openBrandCreate() {
        document.getElementById("brandEditorTitle").innerText = "Thêm thương hiệu";
        document.getElementById("brandForm").reset();
        document.getElementById("brandId").value = "";
        document.getElementById("brandAction").value = "brand-insert";
        brandEditor.classList.remove("is-hidden");
        brandEditor.scrollIntoView({ behavior: 'smooth' });
      }

      function openBrandEdit(id, name, slug, logo, origin) {
        document.getElementById("brandEditorTitle").innerText = "Sửa thương hiệu";
        document.getElementById("brandId").value     = id;
        document.getElementById("brandName").value   = name;
        document.getElementById("brandSlug").value   = slug;
        document.getElementById("brandLogo").value   = logo;
        document.getElementById("brandOrigin").value = origin;
        document.getElementById("brandAction").value = "brand-update";
        brandEditor.classList.remove("is-hidden");
        brandEditor.scrollIntoView({ behavior: 'smooth' });
      }
      function deleteBrand(id) {
          if (confirm("Bạn có chắc chắn muốn xóa thương hiệu này không?")) {
              // Chuyển hướng đến Servlet với action và id cần xóa
              const url = "${pageContext.request.contextPath}/admin/product-categories?action=brand-delete&brandId=" + id;
              window.location.href = url;
          }
      }

      // --- Category Actions ---
      function openCategoryCreate() {
        document.getElementById("categoryEditorTitle").innerText = "Thêm danh mục";
        document.getElementById("categoryForm").reset();
        document.getElementById("categoryId").value     = "";
        document.getElementById("categoryAction").value = "category-insert";
        categoryEditor.classList.remove("is-hidden");
        categoryEditor.scrollIntoView({ behavior: 'smooth' });
      }

      function openCategoryEdit(id, name, slug, parentId, icon) {
        document.getElementById("categoryEditorTitle").innerText = "Sửa danh mục";
        document.getElementById("categoryId").value       = id;
        document.getElementById("categoryName").value     = name;
        document.getElementById("categorySlug").value     = slug;
        document.getElementById("categoryParent").value   = parentId;
        document.getElementById("categoryIcon").value     = icon;
        document.getElementById("categoryAction").value   = "category-update";
        categoryEditor.classList.remove("is-hidden");
        categoryEditor.scrollIntoView({ behavior: 'smooth' });
      }
      function deleteCategory(id) {
          if (confirm("Bạn có chắc chắn muốn xóa danh mục này không?")) {
              // Chuyển hướng đến Servlet với action và id cần xóa
              const url = "${pageContext.request.contextPath}/admin/product-categories?action=category-delete&categoryId=" + id;
              window.location.href = url;
          }
      }

      // --- Event Listeners ---
      document.addEventListener("click", function (e) {
        const action = e.target.closest("[data-action]")?.dataset.action;
        if (!action) return;

        if (action === "brand-new")      openBrandCreate();
        if (action === "brand-cancel")   brandEditor.classList.add("is-hidden");

        if (action === "category-new")   openCategoryCreate();
        if (action === "category-cancel") categoryEditor.classList.add("is-hidden");
      });

      // Tự động tạo slug khi nhập tên
      document.getElementById("brandName").addEventListener("input", function() {
        document.getElementById("brandSlug").value = slugify(this.value);
      });
      document.getElementById("categoryName").addEventListener("input", function() {
        document.getElementById("categorySlug").value = slugify(this.value);
      });
    </script>

  </body>
</html>
