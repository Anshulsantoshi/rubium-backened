package rubiumwebsite.com.Service;

import com.resend.Resend;
import com.resend.services.emails.model.SendEmailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import rubiumwebsite.com.Entity.Client;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    @Value("${spring.resend.api-key:}")
    private String resendApiKey;

    @Async
    public void sendMailToClient(Client client) {
        if (resendApiKey == null || resendApiKey.isBlank()) {
            log.warn("RESEND_API_KEY is not configured; skipping confirmation email for {}", client.getEmail());
            return;
        }

        Resend resend = new Resend(resendApiKey);

        String industryLine = (client.getIndustry() != null && !client.getIndustry().isBlank())
                ? " (Industry: <b>" + escapeHtml(client.getIndustry()) + "</b>)"
                : "";

        String html =
                "<p>Hi " + escapeHtml(client.getFullName()) + ",</p>"
                        + "<p>Thank you for contacting Rubium AI.</p>"
                        + "<p>Your discovery call request has been received by our team.</p>"
                        + "<p>We have received your request regarding <b>\""
                        + escapeHtml(client.getService())
                        + "\"</b>" + industryLine + " and will review your requirements. "
                        + "One of our engineers will reach out shortly using the contact details you provided.</p>"
                        + "<p>You can also contact us directly at "
                        + "<a href=\"mailto:hello.rubiumai@gmail.com\">hello.rubiumai@gmail.com</a>.</p>"
                        + "<p>Best Regards,<br>Rubium AI Team</p>";

        SendEmailRequest request = SendEmailRequest.builder()
                .from("Rubium AI <hello@rubiumai.com>")
                .to(client.getEmail())
                .subject("Thank You for Contacting Rubium AI")
                .html(html)
                .build();

        resend.emails().send(request);
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
