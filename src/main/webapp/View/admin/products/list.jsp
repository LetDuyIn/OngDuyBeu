<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="adm" tagdir="/WEB-INF/tags/admin" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<adm:layout title="Món ăn" active="products" section="Quản lý">
    <div class="page-head">
        <div>
            <h1 class="page-head__title">Danh sách món ăn</h1>
            <p class="page-head__sub">Quản lý thực đơn, giá bán và trạng thái hiển thị của các món ăn.</p>
        </div>
        <div class="page-head__actions">
            <a class="btn btn--primary" href="${ctx}/admin/products?action=create">
                <adm:icon name="plus" size="16" />
                <span>Thêm món mới</span>
            </a>
        </div>
    </div>

    <c:url var="chipAllUrl" value="/admin/products">
        <c:param name="status" value="all" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty category}"><c:param name="category" value="${category}" /></c:if>
    </c:url>
    <c:url var="chipAvailableUrl" value="/admin/products">
        <c:param name="status" value="available" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty category}"><c:param name="category" value="${category}" /></c:if>
    </c:url>
    <c:url var="chipHiddenUrl" value="/admin/products">
        <c:param name="status" value="hidden" />
        <c:if test="${not empty q}"><c:param name="q" value="${q}" /></c:if>
        <c:if test="${not empty category}"><c:param name="category" value="${category}" /></c:if>
    </c:url>

    <div class="card">
        <div class="card__head">
            <nav class="chip-bar" aria-label="Lọc theo trạng thái món">
                <a class="chip ${status == 'all' || empty status ? 'is-active' : ''}" href="${fn:escapeXml(chipAllUrl)}">
                    <span>Tất cả</span>
                    <span class="chip__count"><c:out value="${statusCounts.allCount}" /></span>
                </a>
                <a class="chip ${status == 'available' ? 'is-active' : ''}" href="${fn:escapeXml(chipAvailableUrl)}">
                    <span>Đang bán</span>
                    <span class="chip__count"><c:out value="${statusCounts.availableCount}" /></span>
                </a>
                <a class="chip ${status == 'hidden' ? 'is-active' : ''}" href="${fn:escapeXml(chipHiddenUrl)}">
                    <span>Đã ẩn</span>
                    <span class="chip__count"><c:out value="${statusCounts.hiddenCount}" /></span>
                </a>
            </nav>
            <span class="text-muted">Hiển thị: <strong><c:out value="${pageResult.totalItems}" /></strong> món</span>
        </div>

        <form class="toolbar" method="get" action="${ctx}/admin/products">
            <input type="hidden" name="status" value="${fn:escapeXml(empty status ? 'all' : status)}">
            <div class="toolbar__filters">
                <div class="search-box">
                    <span class="search-box__icon"><adm:icon name="search" size="16" /></span>
                    <label class="visually-hidden" for="filter-q">Tìm kiếm món ăn</label>
                    <input class="form-control" id="filter-q" type="search" name="q"
                           value="${fn:escapeXml(q)}" placeholder="Tìm tên món hoặc mã (vd: P001)...">
                </div>
                <label class="visually-hidden" for="filter-category">Loại món</label>
                <select class="form-control form-control--auto js-auto-submit" id="filter-category" name="category">
                    <option value="">Tất cả loại</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${fn:escapeXml(cat)}" ${cat == category ? 'selected' : ''}>
                            <c:out value="${cat}" />
                        </option>
                    </c:forEach>
                </select>
                <button type="submit" class="btn btn--secondary btn--sm">Lọc</button>
                <c:if test="${not empty q or not empty category or (not empty status and status != 'all')}">
                    <a class="btn btn--ghost btn--sm" href="${ctx}/admin/products">Đặt lại</a>
                </c:if>
            </div>
        </form>

        <div class="card__body card__body--flush">
            <c:choose>
                <c:when test="${empty pageResult.items}">
                    <div class="empty-state">
                        <div class="empty-state__icon"><adm:icon name="utensils" size="22" /></div>
                        <h2 class="empty-state__title">Không tìm thấy món ăn nào</h2>
                        <p class="empty-state__text">Hãy thử thay đổi từ khóa, bộ lọc hoặc thêm món ăn mới vào thực đơn.</p>
                        <a class="btn btn--primary" href="${ctx}/admin/products?action=create">
                            <adm:icon name="plus" size="16" />
                            <span>Thêm món mới</span>
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                            <tr>
                                <th>Món ăn</th>
                                <th>Loại</th>
                                <th class="cell-num">Giá bán</th>
                                <th>Trạng thái</th>
                                <th class="cell-actions">Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="p" items="${pageResult.items}">
                                <c:choose>
                                    <c:when test="${empty p.imgUrl or fn:contains(p.imgUrl, '..') or fn:startsWith(p.imgUrl, '/') or fn:contains(p.imgUrl, ':') or fn:contains(p.imgUrl, '\\\\')}">
                                        <c:set var="imgSrc" value="${ctx}/assets/img/placeholder-food.svg" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="imgSrc" value="${ctx}/assets/img/${fn:escapeXml(p.imgUrl)}" />
                                    </c:otherwise>
                                </c:choose>
                                <tr class="${p.available ? '' : 'is-muted'}">
                                    <td>
                                        <div class="cell-media">
                                            <img class="cell-media__thumb" src="${imgSrc}"
                                                 alt="<c:out value='${p.name}' />" width="42" height="42"
                                                 onerror="this.onerror=null;this.src='${ctx}/assets/img/placeholder-food.svg';">
                                            <div class="cell-media__info">
                                                <span class="cell-media__title"><c:out value="${p.name}" /></span>
                                                <span class="cell-media__sub mono"><c:out value="${p.id}" /></span>
                                            </div>
                                        </div>
                                    </td>
                                    <td><c:out value="${p.categories}" /></td>
                                    <td class="cell-num"><strong><adm:money value="${p.price}" /></strong></td>
                                    <td>
                                        <form method="post" action="${ctx}/admin/products" class="switch-form">
                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                            <input type="hidden" name="action" value="${p.available ? 'hide' : 'restore'}">
                                            <input type="hidden" name="id" value="${fn:escapeXml(p.id)}">
                                            <button type="submit" class="switch ${p.available ? 'is-on' : ''}" role="switch"
                                                    aria-checked="${p.available}"
                                                    aria-label="${p.available ? 'Ẩn món ' : 'Hiện lại món '}${fn:escapeXml(p.name)}">
                                                <span class="switch__thumb"></span>
                                            </button>
                                            <span class="switch-label">${p.available ? 'Đang bán' : 'Đã ẩn'}</span>
                                        </form>
                                    </td>
                                    <td class="cell-actions">
                                        <c:url var="editUrl" value="/admin/products">
                                            <c:param name="action" value="edit" />
                                            <c:param name="id" value="${p.id}" />
                                        </c:url>
                                        <details class="action-menu">
                                            <summary aria-label="Thao tác khác cho ${fn:escapeXml(p.name)}">
                                                <adm:icon name="more-horizontal" size="16" />
                                            </summary>
                                            <div class="action-menu__list">
                                                <a class="menu-item" href="${fn:escapeXml(editUrl)}" data-quick-edit
                                                   data-id="${fn:escapeXml(p.id)}"
                                                   data-name="${fn:escapeXml(p.name)}"
                                                   data-price="${p.price}"
                                                   data-categories="${fn:escapeXml(p.categories)}"
                                                   data-img="${fn:escapeXml(p.imgUrl)}"
                                                   data-available="${p.available}">
                                                    <adm:icon name="edit-2" size="15" />
                                                    <span>Sửa nhanh</span>
                                                </a>
                                                <a class="menu-item" href="${fn:escapeXml(editUrl)}">
                                                    <adm:icon name="edit-2" size="15" />
                                                    <span>Sửa đầy đủ</span>
                                                </a>
                                                <div class="action-menu__divider"></div>
                                                <c:choose>
                                                    <c:when test="${p.available}">
                                                        <form method="post" action="${ctx}/admin/products"
                                                              data-confirm="Bạn có chắc muốn ẩn món &quot;${fn:escapeXml(p.name)}&quot; (${fn:escapeXml(p.id)})? Món sẽ tạm ngưng hiển thị với khách hàng."
                                                              data-confirm-title="Ẩn món ăn"
                                                              data-confirm-ok="Ẩn món">
                                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                                            <input type="hidden" name="action" value="hide">
                                                            <input type="hidden" name="id" value="${fn:escapeXml(p.id)}">
                                                            <button type="submit" class="menu-item menu-item--danger">
                                                                <adm:icon name="eye-off" size="15" />
                                                                <span>Ẩn món</span>
                                                            </button>
                                                        </form>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <form method="post" action="${ctx}/admin/products">
                                                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                                            <input type="hidden" name="action" value="restore">
                                                            <input type="hidden" name="id" value="${fn:escapeXml(p.id)}">
                                                            <button type="submit" class="menu-item">
                                                                <adm:icon name="eye" size="15" />
                                                                <span>Hiện lại</span>
                                                            </button>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </details>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <c:if test="${pageResult.totalItems > 0}">
            <div class="card__footer">
                <adm:pagination result="${pageResult}" />
            </div>
        </c:if>
    </div>

    <%-- Ngăn kéo sửa nhanh món ăn (mở khi bấm Sửa nhanh trên menu hành động) --%>
    <div class="drawer-backdrop" id="quick-edit-drawer" hidden>
        <div class="drawer" role="dialog" aria-modal="true" aria-labelledby="qe-title">
            <div class="drawer__head">
                <h2 class="drawer__title" id="qe-title">Sửa nhanh món ăn</h2>
                <button type="button" class="icon-btn" data-drawer-close aria-label="Đóng ngăn kéo">
                    <adm:icon name="x" size="18" />
                </button>
            </div>
            <div class="drawer__body">
                <form method="post" action="${ctx}/admin/products" novalidate>
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="id" value="">

                    <div class="form-group">
                        <label class="form-label" for="qe-id-display">Mã món</label>
                        <input class="form-control mono" id="qe-id-display" type="text" readonly>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="qe-name">
                            Tên món <span class="required">*</span>
                        </label>
                        <input class="form-control" id="qe-name" name="name" type="text" maxlength="50" required
                               placeholder="Ví dụ: Phở bò tái nạm">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="qe-price">
                            Giá bán (VNĐ) <span class="required">*</span>
                        </label>
                        <input class="form-control" id="qe-price" name="price" type="text" inputmode="numeric" required
                               placeholder="Ví dụ: 45000">
                        <span class="form-hint">Nhập số nguyên dương (đơn vị đồng).</span>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="qe-categories">
                            Loại món <span class="required">*</span>
                        </label>
                        <input class="form-control" id="qe-categories" name="categories" type="text" maxlength="50"
                               list="qe-category-suggestions" required>
                        <datalist id="qe-category-suggestions">
                            <c:forEach var="cat" items="${categories}">
                                <option value="${fn:escapeXml(cat)}"></option>
                            </c:forEach>
                        </datalist>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="qe-img">Ảnh món (trong assets/img/)</label>
                        <input class="form-control" id="qe-img" name="imgUrl" type="text" maxlength="50"
                               placeholder="Ví dụ: pho-bo.jpg (để trống dùng ảnh mặc định)">
                    </div>

                    <div class="form-group">
                        <label class="form-check">
                            <input type="checkbox" name="available" value="1">
                            <span>Đang bán trên thực đơn</span>
                        </label>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn--primary">Lưu thay đổi</button>
                        <button type="button" class="btn btn--secondary" data-drawer-close>Hủy</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</adm:layout>
