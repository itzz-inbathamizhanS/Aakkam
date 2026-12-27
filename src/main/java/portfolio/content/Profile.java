package portfolio.content;

import java.util.List;

/** What the About panel lists. */
public final class Profile {
    private Profile() {
    }

    public record Job(String years, String company, String role) {
    }

    public static final List<Job> EXPERIENCE = List.of(
            new Job("May – Jul 2026", "RGreen Technologies",
                    "Cybersecurity Engineer Intern. Helped implement ISO/IEC 27001 for an e-commerce platform."),
            new Job("Jun 2025 – May 2026", "KARE ACM-W", "Technical Supporter"));

    public static final List<String> CERTIFICATIONS = List.of(
            "(ISC)² Certified in Cybersecurity",
            "Palo Alto Networks Cybersecurity Apprentice",
            "Google IT Support",
            "IBM Java Developer",
            "MongoDB Java Developer Path");
}
