import { MetadataRoute } from "next";

export default function robots(): MetadataRoute.Robots {
  const baseUrl = process.env.NEXT_PUBLIC_APP_URL || "http://localhost:3000";

  return {
    rules: {
      userAgent: "*",
      allow: ["/", "/privacy-policy", "/terms-conditions"],
      disallow: [
        "/api/",
        "/dashboard/",
        "/users/",
        "/roles/",
        "/transactions/",
        "/modules/",
        "/menus/",
        "/monitoring/",
        "/account/",
        "/assets/",
      ],
    },
    sitemap: `${baseUrl}/sitemap.xml`,
  };
}
