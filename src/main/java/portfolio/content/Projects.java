package portfolio.content;

import java.util.List;
import portfolio.content.Project.Fact;
import portfolio.content.Project.Picture;

/** The large projects, in the order the page shows them. */
public final class Projects {
    private Projects() {
    }

    public static final List<Project> ALL = List.of(
            new Project("Aran", "aran", "https://github.com/itzz-inbathamizhanS/Aran", "Team lead",
                    "A data-flow firewall for Indian banks. It cut false OTP alarms from 67,481 to 6 on 32,000 real log lines, compared with plain pattern matching.",
                    List.of(new Picture("work/aran-1.webp"),
                            new Picture("work/aran-2.webp"),
                            new Picture("work/aran-3.webp"))),
            new Project("Q-Lure", "q-lure", "https://github.com/itzz-inbathamizhanS/QLure", "Team project",
                    "Decoy services that explain every verdict. Seven fake services show, rule by rule, why each visit was flagged.",
                    List.of(new Fact("7", "fake services, waiting for visitors", "#1400ff"),
                            new Fact("Why?", "every verdict names the rule behind it", "#080808"),
                            new Fact("0 of 9", "held-out attacks caught in our own test. Still work to do.", "#c94f0e"))),
            new Project("Unbox", "unbox", "https://github.com/itzz-inbathamizhanS/unbox", "Built alone",
                    "Unpacks an archive while it downloads, so the archive itself never has to be saved.",
                    List.of(new Picture("work/unbox-1.webp"),
                            new Picture("work/unbox-2.webp"),
                            new Picture("work/unbox-3.webp"))),
            new Project("Q-CAPS", "q-caps", "https://q-caps.vercel.app", "Team of four",
                    "Learn, test and scan post-quantum cryptography. 36 modules and 599 quiz items, marked on the server.",
                    List.of(new Picture("work/qcaps-1.webp"),
                            new Picture("work/qcaps-2.webp"),
                            new Picture("work/qcaps-3.webp"))));
}
