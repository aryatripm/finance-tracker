import { Metadata } from "next";
import AuthStoreProvider from "@/components/providers/auth-provider";
import { TrackerNavbar } from "./_components/tracker-navbar";
import { HeroSection } from "./_components/hero-section";
import { BankSyncSection } from "./_components/bank-sync-section";
import { CashFlowHeatmapSection } from "./_components/cashflow-heatmap-section";
import { MonthlyCashflowChartSection } from "./_components/monthly-cashflow-chart-section";
import { TransactionLoggingSection } from "./_components/transaction-logging-section";
import { RecurringAndBudgetsSection } from "./_components/recurring-and-budgets-section";
import { AssetPortfolioSection } from "./_components/asset-portfolio-section";
import { SecuritySection } from "./_components/security-section";
import { FaqSection } from "./_components/faq-section";
import { CtaSection } from "./_components/cta-section";
import { TrackerFooter } from "./_components/tracker-footer";

export const revalidate = 3600;

const baseUrl = process.env.NEXT_PUBLIC_APP_URL || "http://localhost:3000";

export const metadata: Metadata = {
  title: "Finance Tracker | Automated Expense Tracking & Complete Financial Reports",
  description:
    "Effortless personal finance with automated bank sync, zero-credential tracking, daily cash flow heatmaps, and comprehensive financial reports.",
  alternates: {
    canonical: baseUrl,
  },
  openGraph: {
    title: "Finance Tracker | Automated Expense Tracking & Complete Financial Reports",
    description:
      "Effortless personal finance with automated bank sync, zero-credential tracking, daily cash flow heatmaps, and comprehensive financial reports.",
    url: baseUrl,
    siteName: "Finance Tracker",
    locale: "en_US",
    type: "website",
  },
  twitter: {
    card: "summary_large_image",
    title: "Finance Tracker | Automated Expense Tracking & Complete Financial Reports",
    description:
      "Effortless personal finance with automated bank sync, zero-credential tracking, daily cash flow heatmaps, and comprehensive financial reports.",
  },
};

export default function FinancialTrackerLandingPage() {
  const jsonLd = {
    "@context": "https://schema.org",
    "@graph": [
      {
        "@type": "SoftwareApplication",
        "@id": `${baseUrl}/#application`,
        name: "Finance Tracker",
        operatingSystem: "Web, iOS",
        applicationCategory: "FinanceApplication",
        offers: {
          "@type": "Offer",
          price: "0",
          priceCurrency: "IDR",
        },
        description:
          "Open-source automated financial tracking, zero-credential bank statement parsing, and comprehensive reporting platform.",
      },
      {
        "@type": "WebPage",
        "@id": `${baseUrl}/#webpage`,
        url: baseUrl,
        name: "Finance Tracker - Landing Page",
        description:
          "Automated financial tracking, credential-free bank sync, daily cash flow heatmaps, and comprehensive reports.",
      },
    ],
  };

  return (
    <AuthStoreProvider>
      <script
        type="application/ld+json"
        dangerouslySetInnerHTML={{ __html: JSON.stringify(jsonLd) }}
      />
      <div className="flex min-h-screen flex-col bg-background text-foreground antialiased selection:bg-success/20 selection:text-success">
        <TrackerNavbar />
        <main className="flex-1 w-full">
          <HeroSection />
          <BankSyncSection />
          <section
            className="w-full px-4 sm:px-6 lg:px-8 py-20 sm:py-24 max-w-7xl mx-auto space-y-24 scroll-mt-16 sm:scroll-mt-20"
            id="features"
          >
            <CashFlowHeatmapSection />
            <MonthlyCashflowChartSection />
            <TransactionLoggingSection />
            <RecurringAndBudgetsSection />
            <AssetPortfolioSection />
          </section>
          <SecuritySection />
          <FaqSection />
          <CtaSection />
        </main>
        <TrackerFooter />
      </div>
    </AuthStoreProvider>
  );
}
