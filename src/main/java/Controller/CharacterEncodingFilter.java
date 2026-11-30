package Controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

/**
 * Đặt mã hóa UTF-8 cho mọi request/response để tiếng Việt không bị lỗi font.
 * Khai báo trong web.xml (chạy TRƯỚC AdminFilter).
 */
public class CharacterEncodingFilter implements Filter {

    private static final String ENCODING = StandardCharsets.UTF_8.name();

    @Override
    public void init(FilterConfig filterConfig) {
        // không cần cấu hình thêm
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding(ENCODING);
        }
        response.setCharacterEncoding(ENCODING);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // không có tài nguyên cần giải phóng
    }
}
