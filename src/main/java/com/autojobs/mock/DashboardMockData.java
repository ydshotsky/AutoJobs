package com.autojobs.mock;

import java.util.List;

public class DashboardMockData {

    public record User(String id, String name, String email, String initials) {
    }

    public record ItemType(String id, String label, String icon, String color) {
    }

    public record Collection(String id, String name, String icon, String color) {
    }

    public record Item(
            String id,
            String title,
            String company,
            String location,
            String salary,
            String itemTypeId,
            String collectionId,
            String deadline,
            String notes
    ) {
    }

    public static final User CURRENT_USER = new User(
            "user-1",
            "Alex Morgan",
            "alex.morgan@example.com",
            "AM"
    );

    public static final List<ItemType> ITEM_TYPES = List.of(
            new ItemType("full-time", "Full-time", "briefcase", "#3b82f6"),
            new ItemType("part-time", "Part-time", "clock", "#6b7280"),
            new ItemType("internship", "Internship", "graduation-cap", "#8b5cf6"),
            new ItemType("contract", "Contract", "file-text", "#f97316"),
            new ItemType("freelance", "Freelance", "pen-tool", "#10b981")
    );

    public static final List<Collection> COLLECTIONS = List.of(
            new Collection("saved", "Saved", "bookmark", "#6b7280"),
            new Collection("applied", "Applied", "send", "#3b82f6"),
            new Collection("interview", "Interview", "calendar-clock", "#f97316"),
            new Collection("offer", "Offer", "badge-check", "#10b981")
    );

    public static final List<Item> ITEMS = List.of(
            new Item(
                    "item-1",
                    "Backend Java Engineer",
                    "Acme Labs",
                    "Berlin, Germany",
                    "€70k - €90k",
                    "full-time",
                    "saved",
                    "2026-12-28",
                    "Strong match for Spring Boot experience."
            ),
            new Item(
                    "item-2",
                    "Platform Engineer",
                    "Northstar Systems",
                    "Remote",
                    "$120k - $145k",
                    "full-time",
                    "saved",
                    "2027-01-05",
                    "Distributed systems role with platform team."
            ),
            new Item(
                    "item-3",
                    "Software Engineer Intern",
                    "Greenfield Tech",
                    "Amsterdam, Netherlands",
                    "€2,800 / month",
                    "internship",
                    "applied",
                    "2026-12-20",
                    "Applied with referral. Awaiting response."
            ),
            new Item(
                    "item-4",
                    "Junior Backend Developer",
                    "Orbit Commerce",
                    "Toronto, Canada",
                    "CAD 75k - CAD 90k",
                    "full-time",
                    "applied",
                    "2026-12-22",
                    "Resume tailored for Java + PostgreSQL."
            ),
            new Item(
                    "item-5",
                    "API Engineer (Contract)",
                    "BluePeak",
                    "London, UK",
                    "£500 / day",
                    "contract",
                    "interview",
                    "2026-12-18",
                    "Technical interview scheduled for next week."
            ),
            new Item(
                    "item-6",
                    "Full Stack Developer",
                    "Launchpad",
                    "Dublin, Ireland",
                    "€65k - €80k",
                    "full-time",
                    "interview",
                    "2026-12-15",
                    "Second round with engineering manager."
            ),
            new Item(
                    "item-7",
                    "Backend Developer",
                    "Summit AI",
                    "Remote (EU)",
                    "€85k - €100k",
                    "full-time",
                    "offer",
                    "2026-12-10",
                    "Offer received. Decision due by end of week."
            )
    );
}
