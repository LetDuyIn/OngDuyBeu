<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<div class="about-page">
    <section class="panel about-section" aria-label="Chúng tôi">
        <div class="about-section__head">
            <span class="about-eyebrow">About Us · Ông Duy bếu</span>
            <h2 class="about-section__title">Chúng tôi</h2>
        </div>

        <article class="founder-card">
            <div class="founder-card__media">
                <img src="${ctx}/assets/img/logo.png" alt="Đỗ Khánh Duy - Founder Ông Duy bếu"
                     onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
            </div>
            <div class="founder-card__body">
                <span class="role-badge">Founder · Khuôn mặt đại diện</span>
                <h3 class="founder-card__name">Đỗ Khánh Duy</h3>
                <p class="member-meta">MSSV: <strong>102240359</strong></p>
                <p class="founder-card__desc">
                    Người thành lập và là khuôn mặt đại diện của thương hiệu Ông Duy bếu.
                </p>
            </div>
        </article>

        <div class="team-grid">
            <article class="team-card">
                <span class="team-card__role">Trưởng bộ phận nhân sự</span>
                <h3 class="team-card__name">Hà Văn Việt</h3>
                <p class="member-meta">MSSV: <strong>102240421</strong></p>
            </article>

            <article class="team-card">
                <span class="team-card__role">Trưởng bộ phận chăm sóc khách hàng</span>
                <h3 class="team-card__name">Nguyễn Quang Huy</h3>
                <p class="member-meta">MSSV: <strong>102240369</strong></p>
            </article>
        </div>
    </section>

    <section class="panel about-section" aria-label="Nhận xét từ đối thủ">
        <div class="about-section__head">
            <h2 class="about-section__title">Nhận xét từ đối thủ</h2>
        </div>

        <div class="quote-grid quote-grid--two">
            <article class="quote-card">
                <div class="quote-card__author">
                    <img class="quote-card__avatar" src="${ctx}/assets/img/colonel-sandel.png"
                         alt="Colonel Sandel"
                         onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
                    <div>
                        <h3 class="quote-card__name">Colonel Sandel</h3>
                        <p class="quote-card__role">Founder KFC</p>
                    </div>
                </div>
                <blockquote class="quote-card__text">
                    “Tôi đã nghĩ công thức 11 gia vị và thảo mộc của KFC là thứ hương vị độc đáo của riêng chúng tôi. Cho đến khi tôi thử món "Gà rán Duy Bếu".”
                </blockquote>
            </article>

            <article class="quote-card">
                <div class="quote-card__author">
                    <img class="quote-card__avatar" src="${ctx}/assets/img/TonyTanCaktiong.jpg"
                         alt="Tony Tan Caktiong"
                         onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
                    <div>
                        <h3 class="quote-card__name">Tony Tan Caktiong</h3>
                        <p class="quote-card__role">Founder Jollibee</p>
                    </div>
                </div>
                <blockquote class="quote-card__text">
                    “Tôi đã nghĩ Jollibee là không có đối thủ ở Đông Nam Á. Đó là cho đến khi chúng tôi đặt chân đến Việt Nam.”
                </blockquote>
            </article>
        </div>
    </section>

    <section class="about-bottom-grid" aria-label="Đánh giá từ chuyên gia, khách hàng và đối tác">
        <article class="panel quote-column">
            <h2 class="quote-column__title">Đánh giá của chuyên gia</h2>
            <div class="quote-card quote-card--flat">
                <div class="quote-card__author">
                    <img class="quote-card__avatar" src="${ctx}/assets/img/GordonRamsay.jpg"
                         alt="Gordon Ramsay"
                         onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
                    <div>
                        <h3 class="quote-card__name">Gordon Ramsay</h3>
                        <p class="quote-card__role">Đầu bếp Michelin</p>
                    </div>
                </div>
                <blockquote class="quote-card__text">
                    “Tôi dành nhiều năm, làm chủ hương vị cho món Beef Wellington của tôi. Tất cả là nhờ món "Gà rán Duy Bếu" tôi đã ăn đêm hôm đó khai mở cho tôi bí mật của ẩm thực.”
                </blockquote>
            </div>
        </article>

        <article class="panel quote-column">
            <h2 class="quote-column__title">Đánh giá của khách hàng</h2>
            <div class="quote-card quote-card--flat">
                <div class="quote-card__author">
                    <img class="quote-card__avatar" src="${ctx}/assets/img/CaseOh.jpg"
                         alt="CaseOH"
                         onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
                    <div>
                        <h3 class="quote-card__name">CaseOH</h3>
                        <p class="quote-card__role">Streamer kiêm chuyên viên đồ ăn nhanh</p>
                    </div>
                </div>
                <blockquote class="quote-card__text">
                    “Tôi đã thử qua rất nhiều hàng đồ ăn nhanh nhưng "Ông Duy Bếu" vẫn có thể khiến tôi ngồi 12 tiếng, bay từ Mỹ sang Việt Nam để thưởng thức.”
                </blockquote>
            </div>
        </article>

        <article class="panel quote-column">
            <h2 class="quote-column__title">Đánh giá của đối tác</h2>
            <div class="quote-card quote-card--flat">
                <div class="quote-card__author">
                    <img class="quote-card__avatar" src="${ctx}/assets/img/GusFring.jpg"
                         alt="Gus Fring"
                         onerror="this.onerror=null;this.src='${ctx}/assets/img/favicon.svg';" />
                    <div>
                        <h3 class="quote-card__name">Gus Fring</h3>
                        <p class="quote-card__role">Ông chủ của Los Pollos Hermanos</p>
                    </div>
                </div>
                <blockquote class="quote-card__text">
                    “Khi tôi ấp ủ ý định mở rộng Los Pollos Hermanos sang Việt Nam, tôi lập tức nhận ra hợp tác với "Ông Duy Bếu" là 1 thương vụ hời hơn là trực tiếp đối đầu.”
                </blockquote>
            </div>
        </article>
    </section>
</div>
