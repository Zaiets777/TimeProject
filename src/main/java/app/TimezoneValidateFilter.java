import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.TimeZone;

@WebFilter("/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String timezoneParam = req.getParameter("timezone");

        if (timezoneParam != null) {
            timezoneParam = timezoneParam.replace(" ", "+");
            TimeZone tz = TimeZone.getTimeZone(timezoneParam);
            if (!timezoneParam.equals("GMT") && tz.getID().equals("GMT") && !timezoneParam.startsWith("UTC")) {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                res.setContentType("text/html; charset=UTF-8");
                res.getWriter().write("<h1>Invalid timezone</h1>");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}