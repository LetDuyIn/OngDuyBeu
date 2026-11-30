<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isEdit" value="${mode == 'edit'}" />
<c:set var="pageTitle" value="${isEdit ? 'Sửa món ăn' : 'Thêm món ăn mới'}" />

<adm:layout title="${pageTitle}" active="products" section="Quản lý">
    <div class="page-head">
        <div>
            <h1 class="page-head__title"><c:out value="${pageTitle}" /></h1>
            <p class="page-head__sub">
                ${isEdit ? 'Cập nhật tên món, giá bán, phân loại và hình ảnh hiển thị.' : 'Nhập đầy đủ thông tin món ăn mới để thêm vào thực đơn.'}
            </p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--secondary" href="${ctx}/admin/products">
                <adm:icon name="arrow-left" size="16" />
                <span>Quay lại danh sách</span>
            </a>
        </div>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert--error" role="alert">
            <adm:icon name="alert-circle" size="18" />
            <div class="alert__body">Vui lòng kiểm tra lại các thông tin bị lỗi bên dưới.</div>
        </div>
    </c:if>

    <div class="card">
        <div class="card__head">
            <div>
                <h2 class="card__title">Thông tin món ăn</h2>
                <p class="card__sub">Các trường có dấu (*) là bắt buộc.</p>
            </div>
            <c:if test="${isEdit}">
                <span class="badge badge--info badge--plain mono"><c:out value="${product.id}" /></span>
            </c:if>
        </div>
        <div class="card__body">
            <form class="form" method="post" action="${ctx}/admin/products" novalidate>
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                <c:if test="${isEdit}">
                    <input type="hidden" name="id" value="${fn:escapeXml(product.id)}">
                </c:if>

                <div class="form-grid">
                    <c:if test="${isEdit}">
                        <div class="form-group">
                            <label class="form-label" for="product-id">Mã món</label>
                            <input class="form-control mono" id="product-id" type="text"
                                   value="${fn:escapeXml(product.id)}" readonly>
                            <span class="form-hint">Mã món được tạo tự động và không thể thay đổi.</span>
                        </div>
                    </c:if>

                    <div class="form-group ${isEdit ? '' : 'form-group--full'}">
                        <label class="form-label" for="product-name">
                            Tên món <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.name ? 'is-invalid' : ''}"
                               id="product-name" name="name" type="text" maxlength="50" required
                               value="${fn:escapeXml(product.name)}" placeholder="Ví dụ: Phở bò tái nạm">
                        <c:if test="${not empty errors.name}">
                            <span class="form-error"><c:out value="${errors.name}" /></span>
                        </c:if>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="product-price">
                            Giá bán (VNĐ) <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.price ? 'is-invalid' : ''}"
                               id="product-price" name="price" type="text" inputmode="numeric" required
                               value="${fn:escapeXml(rawPrice)}" placeholder="Ví dụ: 45000">
                        <c:if test="${not empty errors.price}">
                            <span class="form-error"><c:out value="${errors.price}" /></span>
                        </c:if>
                        <span class="form-hint">Nhập số nguyên dương (đơn vị đồng, tối đa 2.147.483.647).</span>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="product-categories">
                            Loại món <span class="required">*</span>
                        </label>
                        <input class="form-control ${not empty errors.categories ? 'is-invalid' : ''}"
                               id="product-categories" name="categories" type="text" maxlength="50"
                               list="category-suggestions" required
                               value="${fn:escapeXml(product.categories)}"
                               placeholder="Ví dụ: Món nước, Cơm, Đồ uống...">
                        <datalist id="category-suggestions">
                            <c:forEach var="cat" items="${categories}">
                                <option value="${fn:escapeXml(cat)}"></option>
                            </c:forEach>
                        </datalist>
                        <c:if test="${not empty errors.categories}">
                            <span class="form-error"><c:out value="${errors.categories}" /></span>
                        </c:if>
                    </div>

                    <div class="form-group form-group--full">
                        <label class="form-label" for="product-img">Ảnh món (tên file trong assets/img/)</label>
                        <input class="form-control ${not empty errors.imgUrl ? 'is-invalid' : ''}"
                               id="product-img" name="imgUrl" type="text" maxlength="50"
                               value="${fn:escapeXml(product.imgUrl)}"
                               placeholder="Ví dụ: pho-bo.jpg (để trống sẽ dùng ảnh mặc định)">
                        <c:if test="${not empty errors.imgUrl}">
                            <span class="form-error"><c:out value="${errors.imgUrl}" /></span>
                        </c:if>
                        <span class="form-hint">
                            Tối đa 50 ký tự, chỉ chấp nhận tên file hoặc đường dẫn tương đối an toàn (không chứa .. hoặc :).
                        </span>
                    </div>

                    <div class="form-group form-group--full">
                        <label class="form-check">
                            <input type="checkbox" name="available" value="1" ${product.available ? 'checked' : ''}>
                            <span>Đang bán (hiển thị món trên thực đơn khách hàng)</span>
                        </label>
                    </div>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn--primary">${isEdit ? 'Lưu thay đổi' : 'Thêm món ăn'}</button>
                    <a class="btn btn--secondary" href="${ctx}/admin/products">Hủy</a>
                </div>
            </form>
        </div>
    </div>
</adm:layout>
