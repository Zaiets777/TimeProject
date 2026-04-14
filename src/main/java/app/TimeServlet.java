import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        WebApplicationTemplateResolver templateResolver = new WebApplicationTemplateResolver(
                JavaxServletWebApplication.buildApplication(getServletContext())
        );
        templateResolver.setPrefix("/WEB-INF/templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCharacterEncoding("UTF-8");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String timezoneParam = req.getParameter("timezone");
        String finalTimezone = "UTC";

        if (timezoneParam != null) {
            finalTimezone = timezoneParam.replace(" ", "+");
            Cookie tzCookie = new Cookie("lastTimezone", finalTimezone);
            tzCookie.setMaxAge(60 * 60 * 24 * 30);
            resp.addCookie(tzCookie);
        } else {
            Cookie[] cookies = req.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("lastTimezone".equals(cookie.getName())) {
                        finalTimezone = cookie.getValue();
                        break;
                    }
                }
            }
        }

        TimeZone tz = TimeZone.getTimeZone(finalTimezone);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
        sdf.setTimeZone(tz);
        String formattedTime = sdf.format(new Date());

        resp.setContentType("text/html; charset=UTF-8");
        WebContext context = new WebContext(
                JavaxServletWebApplication.buildApplication(getServletContext()).buildExchange(req, resp)
        );
        context.setVariable("time", formattedTime);

        templateEngine.process("time", context, resp.getWriter());
    }
}